package repository;

import java.util.List;
import java.util.Optional;

/** Generic repository contract (works with Booking, Guest, Room... any model class). */
public interface Repository<T, ID> {
    void save(T entity);
    Optional<T> findById(ID id);
    List<T> findAll();
    boolean deleteById(ID id);
    boolean existsById(ID id);
    int count();
}
