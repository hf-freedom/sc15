package com.logistics.service;

import com.logistics.entity.Site;
import com.logistics.entity.TransitNode;
import com.logistics.store.DataStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TransitService {

    @Autowired
    private DataStore dataStore;

    public List<TransitNode> generateTransitNodes(String orderId, String senderSiteId, String receiverSiteId) {
        List<TransitNode> nodes = new ArrayList<>();

        Site senderSite = dataStore.getSites().get(senderSiteId);
        Site receiverSite = dataStore.getSites().get(receiverSiteId);

        if (senderSite == null || receiverSite == null) {
            return nodes;
        }

        int sequence = 1;

        if (senderSite.getParentHubId() != null) {
            TransitNode senderNode = new TransitNode();
            senderNode.setId(UUID.randomUUID().toString());
            senderNode.setOrderId(orderId);
            senderNode.setSequence(sequence++);
            senderNode.setSiteId(senderSite.getId());
            senderNode.setSiteName(senderSite.getName());
            senderNode.setNodeType(TransitNode.NodeType.SENDER_SITE);
            senderNode.setStatus(TransitNode.NodeStatus.PENDING);
            senderNode.setEstimatedArrivalTime(LocalDateTime.now().plusHours(1));
            nodes.add(senderNode);

            Site senderHub = dataStore.getSites().get(senderSite.getParentHubId());
            if (senderHub != null && !senderHub.getId().equals(senderSite.getId())) {
                TransitNode hubNode = new TransitNode();
                hubNode.setId(UUID.randomUUID().toString());
                hubNode.setOrderId(orderId);
                hubNode.setSequence(sequence++);
                hubNode.setSiteId(senderHub.getId());
                hubNode.setSiteName(senderHub.getName());
                hubNode.setNodeType(TransitNode.NodeType.TRANSIT_HUB);
                hubNode.setStatus(TransitNode.NodeStatus.PENDING);
                hubNode.setEstimatedArrivalTime(LocalDateTime.now().plusHours(4));
                nodes.add(hubNode);
            }
        }

        if (receiverSite.getParentHubId() != null) {
            Site receiverHub = dataStore.getSites().get(receiverSite.getParentHubId());
            if (receiverHub != null) {
                boolean hubAlreadyAdded = nodes.stream()
                        .anyMatch(n -> receiverHub.getId().equals(n.getSiteId()));
                
                if (!hubAlreadyAdded) {
                    TransitNode hubNode = new TransitNode();
                    hubNode.setId(UUID.randomUUID().toString());
                    hubNode.setOrderId(orderId);
                    hubNode.setSequence(sequence++);
                    hubNode.setSiteId(receiverHub.getId());
                    hubNode.setSiteName(receiverHub.getName());
                    hubNode.setNodeType(TransitNode.NodeType.TRANSIT_HUB);
                    hubNode.setStatus(TransitNode.NodeStatus.PENDING);
                    hubNode.setEstimatedArrivalTime(LocalDateTime.now().plusHours(24));
                    nodes.add(hubNode);
                }
            }
        }

        boolean receiverAlreadyAdded = nodes.stream()
                .anyMatch(n -> receiverSite.getId().equals(n.getSiteId()));
        
        if (!receiverAlreadyAdded) {
            TransitNode receiverNode = new TransitNode();
            receiverNode.setId(UUID.randomUUID().toString());
            receiverNode.setOrderId(orderId);
            receiverNode.setSequence(sequence);
            receiverNode.setSiteId(receiverSite.getId());
            receiverNode.setSiteName(receiverSite.getName());
            receiverNode.setNodeType(TransitNode.NodeType.RECEIVER_SITE);
            receiverNode.setStatus(TransitNode.NodeStatus.PENDING);
            receiverNode.setEstimatedArrivalTime(LocalDateTime.now().plusHours(28));
            nodes.add(receiverNode);
        }

        return nodes;
    }

    public void updateNodeStatus(String orderId, String siteId, TransitNode.NodeStatus status) {
    }
}
