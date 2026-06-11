package com.securebackup.repository;

import com.securebackup.entity.StoredFile;
import com.securebackup.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoredFileRepository extends JpaRepository<StoredFile, Long> {

    List<StoredFile> findByUserOrderByIdDesc(User user);

    Optional<StoredFile> findByIdAndUser(Long id, User user);
}
