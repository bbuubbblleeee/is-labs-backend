package itmo.is.storage;

import com.arjuna.ats.arjuna.common.Uid;
import com.arjuna.ats.arjuna.state.InputObjectState;
import com.arjuna.ats.arjuna.state.OutputObjectState;
import com.arjuna.ats.jta.xa.XidImple;
import itmo.is.config.RecoveryNamedResource;

import javax.transaction.xa.XAException;
import javax.transaction.xa.XAResource;
import javax.transaction.xa.Xid;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.UUID;

import static java.nio.file.StandardCopyOption.ATOMIC_MOVE;
import static java.nio.file.StandardOpenOption.*;

final class FileXaResource implements RecoveryNamedResource {
    private final ImportFileStorage storage;
    private final Path journal;
    private Xid xid;
    private boolean uploaded;

    FileXaResource(ImportFileStorage storage, Path journal) {
        this.storage = storage;
        this.journal = journal;
    }

    synchronized String upload(byte[] bytes) {
        String key = "imports/" + UUID.randomUUID();
        try {
            Path record = record(xid);
            Path temp = record.resolveSibling(record.getFileName() + ".tmp");
            try (FileChannel file = FileChannel.open(temp, CREATE_NEW, WRITE)) {
                // превращаем в байты UTF-8
                ByteBuffer buffer = ByteBuffer.wrap(key.getBytes(StandardCharsets.UTF_8));
                while (buffer.hasRemaining()) {
                    file.write(buffer);
                }
                file.force(true);
            }
            Files.move(temp, record, ATOMIC_MOVE);
            syncDirectory();
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось записать файловую XA-ветку", e);
        }
        storage.put(key, bytes);
        uploaded = true;
        return key;
    }

    @Override
    public void start(Xid xid, int flags) throws XAException {
        if (flags != TMNOFLAGS || this.xid != null) {
            throw new XAException(XAException.XAER_PROTO);
        }
        this.xid = xid;
    }

    @Override
    public void end(Xid xid, int flags) {}

    @Override
    public synchronized int prepare(Xid xid) throws XAException {
        if (!uploaded) {
            throw new XAException(XAException.XA_RBROLLBACK);
        }
        return XA_OK;
    }

    @Override
    public synchronized void commit(Xid xid, boolean onePhase) throws XAException {
        if (onePhase) {
            rollback(xid);
            throw new XAException(XAException.XA_RBPROTO);
        }
        finish(xid, false);
    }

    @Override
    public synchronized void rollback(Xid xid) throws XAException {
        finish(xid, true);
    }

    private void finish(Xid xid, boolean deleteObject) throws XAException {
        try {
            Path record = record(xid);
            if (deleteObject) {
                try {
                    storage.delete(Files.readString(record));
                } catch (NoSuchFileException e) {
                    return;
                }
            }
            if (Files.deleteIfExists(record)) {
                syncDirectory();
            }
        } catch (IOException | RuntimeException e) {
            throw resourceError(e);
        }
    }

    @Override
    public Xid[] recover(int flags) throws XAException {
        if ((flags & TMSTARTRSCAN) == 0) {
            return new Xid[0];
        }
        try (var files = Files.newDirectoryStream(journal, "*.xa")) {
            var branches = new ArrayList<Xid>();
            for (Path file : files) {
                String name = file.getFileName().toString();
                byte[] encoded = Base64.getUrlDecoder().decode(name.substring(0, name.length() - 3));
                branches.add(XidImple.unpack(new InputObjectState(Uid.nullUid(), "", encoded)));
            }
            return branches.toArray(Xid[]::new);
        } catch (IOException | IllegalArgumentException e) {
            throw resourceError(e);
        }
    }

    private Path record(Xid xid) throws IOException {
        var state = new OutputObjectState();
        XidImple.pack(state, new XidImple(xid));
        return journal.resolve(Base64.getUrlEncoder().withoutPadding().encodeToString(state.buffer()) + ".xa");
    }

    private void syncDirectory() throws IOException {
        try (FileChannel directory = FileChannel.open(journal, READ)) {
            directory.force(true);
        }
    }

    @Override
    public String getJndiName() {
        return "lab3/S3";
    }

    @Override
    public boolean isSameRM(XAResource other) {
        return other instanceof FileXaResource resource && journal.equals(resource.journal);
    }

    @Override
    public void forget(Xid xid) throws XAException {
        // xaer_nota - указанный Xid неизвестен ресурсу
        throw new XAException(XAException.XAER_NOTA);
    }

    @Override
    public int getTransactionTimeout() {
        return 0;
    }

    @Override
    public boolean setTransactionTimeout(int seconds) {
        return false;
    }

    private XAException resourceError(Exception cause) {
        XAException error = new XAException(XAException.XAER_RMFAIL);
        error.initCause(cause);
        return error;
    }
}
