package lab1;

import jade.core.Agent;
import jade.core.AID;
import jade.domain.AMSService;
import jade.domain.FIPAAgentManagement.*;
import jade.core.behaviours.*;
import jade.lang.acl.*;

public class AMain extends Agent {

    @Override
    public void setup() {
        System.out.println("Agent " + getAID().getName() + " is ready");

        addBehaviour(new CyclicBehaviour(this) {
            @Override
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    System.out.println(myAgent.getLocalName()
                            + " received: " + msg.getContent()
                            + " (от " + msg.getSender().getLocalName() + ")");
                }
                else {
                    block();
                }
            }
        });

        // получаем всех остальных агентов через белые страницы
        AMSAgentDescription[] agents;
        try {
            SearchConstraints c = new SearchConstraints();
            c.setMaxResults(-1L);
            agents = AMSService.search(this, new AMSAgentDescription(), c);
        }
        catch (Exception e) {
            System.out.println("Problem searching AMS: " + e);
            e.printStackTrace();
            return;
        }

        // ждем остальных агентов
        try { Thread.sleep(2000); } catch (InterruptedException e) { e.printStackTrace(); }

        // отправляем каждому агенту Ping
        for (AMSAgentDescription desc : agents) {
            AID agentID = desc.getName();
            String name = agentID.getLocalName();

            ACLMessage msg = new ACLMessage(ACLMessage.INFORM);
            msg.addReceiver(agentID);
            msg.setLanguage("English");
            msg.setContent("Ping");
            send(msg);
            System.out.println(getLocalName() + " -> Ping to " + name);

            if (name.equals("B") || name.equals("C")) {
                ACLMessage pong = blockingReceive();
                if (pong != null) {
                    System.out.println(getLocalName() + " received: "
                            + pong.getContent()
                            + " (from " + pong.getSender().getLocalName() + ")");
                }
            }
        }
        System.out.println("[" + getLocalName() + "] mailing is complete");
    }
}