package net.sourceforge.plantuml.eclipse.utils;

public interface ExternalProcessor {
    String getLabel();

    void send(DiagramTextProvider diagramTextProvider, String text);
}
