package com.otus.highload.config;

import com.hazelcast.config.*;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.nio.serialization.DataSerializableFactory;
import com.hazelcast.nio.serialization.IdentifiedDataSerializable;
import com.otus.highload.model.Message;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HazelcastConfig {

    @Bean
    public HazelcastInstance hazelcastInstance() {
        Config config = new Config();
        config.setClusterName("dialog-cluster");

        SerializationConfig serializationConfig = new SerializationConfig();
        serializationConfig.addDataSerializableFactory(1, new MessageDataSerializableFactory());
        config.setSerializationConfig(serializationConfig);

        MapConfig mapConfig = new MapConfig("messages");
        mapConfig.setBackupCount(1);
        mapConfig.setTimeToLiveSeconds(0);
        mapConfig.setMaxIdleSeconds(0);

        EvictionConfig evictionConfig = new EvictionConfig();
        evictionConfig.setEvictionPolicy(EvictionPolicy.NONE);
        evictionConfig.setMaxSizePolicy(MaxSizePolicy.PER_NODE);
        mapConfig.setEvictionConfig(evictionConfig);

        mapConfig.addIndexConfig(new IndexConfig(IndexType.HASH, "fromUserId"));
        mapConfig.addIndexConfig(new IndexConfig(IndexType.HASH, "toUserId"));
        mapConfig.addIndexConfig(new IndexConfig(IndexType.SORTED, "createdAt"));

        config.addMapConfig(mapConfig);

        NetworkConfig networkConfig = new NetworkConfig();
        networkConfig.setPort(5701);
        networkConfig.setPortAutoIncrement(true);

        JoinConfig joinConfig = new JoinConfig();
        joinConfig.getMulticastConfig().setEnabled(false);
        joinConfig.getTcpIpConfig().setEnabled(true).addMember("hazelcast:5701");
        networkConfig.setJoin(joinConfig);

        config.setNetworkConfig(networkConfig);

        return Hazelcast.newHazelcastInstance(config);
    }
}

class MessageDataSerializableFactory implements DataSerializableFactory {

    @Override
    public IdentifiedDataSerializable create(int typeId) {
        if (typeId == 1) {
            return new MessageIdentifiedDataSerializable();
        }
        return null;
    }
}

class MessageIdentifiedDataSerializable implements IdentifiedDataSerializable {

    private Message message;

    public MessageIdentifiedDataSerializable() {

    }

    public MessageIdentifiedDataSerializable(Message message) {
        this.message = message;
    }

    public Message getMessage() {
        return message;
    }

    @Override
    public int getFactoryId() {
        return 1;
    }

    @Override
    public int getClassId() {
        return 1;
    }

    @Override
    public void writeData(com.hazelcast.nio.ObjectDataOutput out) throws java.io.IOException {
        out.writeString(message.getId());
        out.writeString(message.getFromUserId());
        out.writeString(message.getToUserId());
        out.writeString(message.getText());
        out.writeString(message.getCreatedAt().toString());
    }

    @Override
    public void readData(com.hazelcast.nio.ObjectDataInput in) throws java.io.IOException {
        message = new Message();
        message.setId(in.readString());
        message.setFromUserId(in.readString());
        message.setToUserId(in.readString());
        message.setText(in.readString());
        message.setCreatedAt(java.time.LocalDateTime.parse(in.readString()));
    }
}