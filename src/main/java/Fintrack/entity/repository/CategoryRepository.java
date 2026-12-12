
package Fintrack.repository;

import Fintrack.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository
        extends JpaRepository<Category, Long> {

    List<Category> findByType(String type);

    Optional<Category> findByNameAndType(String name, String type);
}
