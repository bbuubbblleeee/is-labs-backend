package itmo.is.dto.resolver;


public interface Resolver<M, D> {
    M resolve(D dto);

}
