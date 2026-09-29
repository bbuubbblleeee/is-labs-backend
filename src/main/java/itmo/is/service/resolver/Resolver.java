package itmo.is.service.resolver;


public interface Resolver<M, D> {
    M resolve(D dto);

}
