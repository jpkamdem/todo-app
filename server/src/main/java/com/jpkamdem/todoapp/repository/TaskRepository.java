package com.jpkamdem.todoapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.jpkamdem.todoapp.model.Task;
import com.jpkamdem.todoapp.model.TaskStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {

  @Query("""
      select t from Task t
      join t.owner o
      where o.id = :ownerId
      order by t.createdAt desc
      """)
  List<Task> findAllByOwnerId(@Param("ownerId") UUID ownerId);

  @Query("""
      select t from Task t
      join t.owner o
      where o.id = :ownerId and t.status = :status
      order by t.createdAt desc
      """)
  List<Task> findAllByOwnerIdAndStatus(@Param("ownerId") UUID ownerId, @Param("status") TaskStatus status);

  Optional<Task> findByIdAndOwnerId(UUID id, UUID ownerId);
}