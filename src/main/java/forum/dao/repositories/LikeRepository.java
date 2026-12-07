package forum.dao.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.repository.CrudRepository;

import forum.dao.entities.Like;

public interface LikeRepository extends CrudRepository<Like, Long> {

    List<Like> findByCommentId(Long commentId);

    List<Like> findByUserId(Long commentId);

    Boolean existsByUserIdAndCommentId(Long userId, Long commentId);
}