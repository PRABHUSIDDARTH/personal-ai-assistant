package com.pstech.ai_assistant.repository;

import com.pstech.ai_assistant.model.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    List<Chat> findAllByOrderByTimestampDesc();
}