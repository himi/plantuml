package net.sourceforge.plantuml.ugraphic;


import net.sourceforge.plantuml.FileFormatOption.IGraphicsFactory;
import net.sourceforge.plantuml.awt.geom.Dimension2D;
import net.sourceforge.plantuml.ugraphic.color.ColorMapper;
import net.sourceforge.plantuml.ugraphic.color.HColor;

public interface IUGraphicFactory extends IGraphicsFactory {
	UGraphic createUGraphic(HColor backcolor, ColorMapper colorMapper,
                            double scale,
                            Dimension2D dim);
}
