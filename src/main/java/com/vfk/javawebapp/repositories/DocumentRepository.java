package com.vfk.javawebapp.repositories;

import com.vfk.javawebapp.entities.Document;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    Optional<Document> findByIdAndOwnerId(Long id, Long ownerId);

    List<Document> findAllByOwnerIdOrderByCreatedAtDesc(Long ownerId);
}
