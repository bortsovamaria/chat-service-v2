package com.otus.highload.repository;

import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import com.otus.highload.model.Message;
import com.otus.highload.service.DialogEntryProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Repository
@RequiredArgsConstructor
public class HazelcastMessageRepository {

    private final HazelcastInstance hazelcastInstance;
    private static final String MAP_NAME = "messages";

    public Optional<List<Message>> findDialog(String fromUserId, String toUserId) {
        try {
            IMap<String, Message> map = hazelcastInstance.getMap(MAP_NAME);
            Map<String, Message> results = map.executeOnEntries(
                    new DialogEntryProcessor(fromUserId, toUserId));
            List<Message> messages = results.values().stream()
                    .filter(Objects::nonNull)
                    .map(obj -> (Message) obj)
                    .sorted(Comparator.comparing(Message::getCreatedAt))
                    .collect(Collectors.toList());
            return messages.isEmpty() ? Optional.empty() : Optional.of(messages);
        } catch (Exception e) {
            log.error("Error executing dialog processor", e);
            return Optional.empty();
        }
    }

    public void addMessage(Message message) {
        try {
            IMap<String, Message> map = hazelcastInstance.getMap(MAP_NAME);
            map.lock(message.getId());
            try {
                map.put(message.getId(), message);
                log.debug("Message added with id: {}", message.getId());
            } finally {
                map.unlock(message.getId());
            }
        } catch (Exception e) {
            log.error("Error adding message", e);
            throw new RuntimeException("Failed to save message", e);
        }
    }
}