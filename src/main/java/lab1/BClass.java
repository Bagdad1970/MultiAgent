package lab1;

import jade.core.Agent;
import jade.core.behaviours.*;
import jade.lang.acl.*;

public class BClass extends Agent {

    @Override
    protected void setup() {
        System.out.println("Привет! агент " + getAID().getName() + " готов.");

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg == null) {
                    block();
                    return;
                }

                String content = msg.getContent();
                System.out.println(" – " + myAgent.getLocalName()
                        + " received: " + content
                        + " (от " + msg.getSender().getLocalName() + ")");

                ACLMessage reply = msg.createReply();
                if ("Ping".equalsIgnoreCase(content)) {
                    reply.setPerformative(ACLMessage.INFORM);
                    reply.setContent("Pong");
                }
                else {
                    reply.setPerformative(ACLMessage.NOT_UNDERSTOOD);
                    reply.setContent("Expected Ping, got: " + content);
                }
                send(reply);
            }
        });
    }
}