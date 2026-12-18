package com.harness.hud;

import com.harness.agent.Agent;
import com.harness.agent.event.AgentEvent;
import com.harness.context.TokenEstimator;
import org.springframework.ai.chat.messages.Message;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

import static com.harness.hud.BodyPart.*;

@Component
public class Hud {

    private final MachineViewPrinter machineViewPrinter;
    private final Agent agent;

    public Hud(MachineViewPrinter machineViewPrinter, Agent agent) {
        this.machineViewPrinter = machineViewPrinter;
        this.agent = agent;
    }

    @EventListener
    public void onTurnStarted(AgentEvent.TurnStarted event) {
        String userInput = event.userMessage();
        machineViewPrinter.showOrder(userInput);
        List<Message> promptMessages = agent.conversation().toPromptMessages();
        machineViewPrinter.showContext(promptMessages, TokenEstimator.estimate(promptMessages));
    }

    @EventListener
    public void onTurnFinished(AgentEvent.TurnFinished event) {
        machineViewPrinter.showTurnFinished(event.duration());
    }

    @EventListener(ApplicationStartedEvent.class)
    public void onApplicationStarted(ApplicationStartedEvent event) {
        machineViewPrinter.showBootLog(collectBootLines(event.getApplicationContext().getBeanDefinitionCount()));
    }

    private List<BootLine> collectBootLines(int beanDefinitionCount) {
        List<BootLine> lines = new ArrayList<>();
        lines.add(BootLine.of(POWER_CELL, BootStatus.ONLINE,
                "спринг контекст " + LanguageUtils.plural(beanDefinitionCount, "бин", ",бина", "бинов")));
        lines.add(BootLine.of(NEUROPROCESSOR, BootStatus.ONLINE, agent.chatModel()));
        lines.add(BootLine.of(MEMORY_BANK, BootStatus.ONLINE, agent.conversation().getClass().getSimpleName()));
        lines.add(BootLine.of(DIAGNOSTIC_BUS, BootStatus.ONLINE, "agent events: " + AgentEvent.class.getPermittedSubclasses().length));
        return lines;
    }

    //@EventListener
    public void onAgentSpokeEvent(AgentEvent.AgentSpoke event) {
        String assistantMessage = event.assistantMessage();
        boolean containsRussian = java.util.regex.Pattern
                .compile("[А-Яа-яЁё]")
                .matcher(assistantMessage)
                .find();

        if (containsRussian) {
            System.err.println("Не говори со мной по русски");
            throw new RuntimeException(assistantMessage);
        }
    }
}
