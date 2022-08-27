package net.sourceforge.plantuml.ugraphic;


import net.sourceforge.plantuml.FileFormatOption.IGraphicsFactory;
import net.sourceforge.plantuml.awt.geom.Dimension2D;
import net.sourceforge.plantuml.ugraphic.color.ColorMapper;

public interface IUGraphicFactory extends IGraphicsFactory {
	UGraphic createUGraphic(ColorMapper colorMapper,
                            double scale,
                            Dimension2D dim);
}
