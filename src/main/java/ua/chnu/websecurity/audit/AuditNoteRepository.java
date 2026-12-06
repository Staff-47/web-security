package ua.chnu.websecurity.audit;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditNoteRepository extends JpaRepository<AuditNote, Long> {

    List<AuditNote> findAllByOrderByIdDesc(Pageable pageable);

    List<AuditNote> findByUsernameOrderByIdDesc(String username, Pageable pageable);
}
