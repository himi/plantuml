package net.sourceforge.plantuml.eclipse.views.actions;

import net.sourceforge.plantuml.eclipse.utils.Diagram;
import net.sourceforge.plantuml.eclipse.utils.ExternalProcessor;
import net.sourceforge.plantuml.eclipse.views.DiagramImageControl;

/** Sync with PPT
 * 
 * @author himi
 * 
 */
public class ExternalAction extends DiagramImageAction {
    private ExternalProcessor externalProcessor;

    public ExternalAction(ExternalProcessor ep, DiagramImageControl control, Diagram diagram) {
		super(control, diagram);
		this.externalProcessor = ep;
        setText(ep.getLabel());
    }

    @Override
    public void run() {
        externalProcessor.send(diagram.getDiagramTextProvider(), diagram.getTextDiagram());
    }
}
