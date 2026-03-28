package DAO;


import java.util.List;
import java.util.Optional;

public interface Dao<T> {
    Optional<T> get(int id);
    List<T> getAll();
    int save(T t);
    boolean update(T t);
    boolean delete(T t);
}