package com.otus.highload.service;

import com.hazelcast.map.EntryProcessor;
import com.otus.highload.model.Message;

import java.io.Serializable;
import java.util.*;
import java.util.Map.Entry;

public class DialogEntryProcessor implements EntryProcessor<String, Message, Message>, Serializable {
    
    private final String userId1;
    private final String userId2;
    
    public DialogEntryProcessor(String userId1, String userId2) {
        this.userId1 = userId1;
        this.userId2 = userId2;
    }
    
    @Override
    public Message process(Entry<String, Message> entry) {
        Message message = entry.getValue();
        
        // Проверяем, относится ли сообщение к диалогу между двумя пользователями
        if ((message.getFromUserId().equals(userId1) && message.getToUserId().equals(userId2)) ||
            (message.getFromUserId().equals(userId2) && message.getToUserId().equals(userId1))) {
            return message;
        }
        return null;
    }
    
    @Override
    public EntryProcessor<String, Message, Message> getBackupProcessor() {
        return null;
    }
}