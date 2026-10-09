package itmo.is.dto.mapper;


public interface Mapper<M, D> {
    M mapToModel(D dto);

}
