package itmo.is.mapper;


public interface Mapper<M, D, R> {
    M toEntity(D dto);
    R toResponse(M entity);
}
