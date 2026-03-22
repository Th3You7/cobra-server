package com.cobra.server.repository;

import com.cobra.server.entity.Source;
import com.cobra.server.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SourceRepository extends JpaRepository<Source, UUID> {

    List<Source> findByGlobalTrue();

    List<Source> findByUser(User user);

    Page<Source> findAll(Pageable pageable);

    List<Source> findByScope(String scope);
}
