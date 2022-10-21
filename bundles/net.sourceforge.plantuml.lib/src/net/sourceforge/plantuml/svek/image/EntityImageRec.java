/* ========================================================================
 * PlantUML : a free UML diagram generator
 * ========================================================================
 *
 * (C) Copyright 2009-2020, Arnaud Roques
 *
 * Project Info:  https://plantuml.com
 * 
 * If you like this project or if you find it useful, you can support us at:
 * 
 * https://plantuml.com/patreon (only 1$ per month!)
 * https://plantuml.com/paypal
 * 
 * This file is part of PlantUML.
 *
 * THE ACCOMPANYING PROGRAM IS PROVIDED UNDER THE TERMS OF THIS ECLIPSE PUBLIC
 * LICENSE ("AGREEMENT"). [Eclipse Public License - v 1.0]
 * 
 * ANY USE, REPRODUCTION OR DISTRIBUTION OF THE PROGRAM CONSTITUTES
 * RECIPIENT'S ACCEPTANCE OF THIS AGREEMENT.
 * 
 * You may obtain a copy of the License at
 * 
 * http://www.eclipse.org/legal/epl-v10.html
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * 
 *
 * Original Author:  Arnaud Roques
 * Contribution: Hisashi Miyashita
 */
package net.sourceforge.plantuml.svek.image;

import java.util.Collections;

import net.sourceforge.plantuml.ColorParam;
import net.sourceforge.plantuml.Dimension2DDouble;
import net.sourceforge.plantuml.FontParam;
import net.sourceforge.plantuml.ISkinParam;
import net.sourceforge.plantuml.LineConfigurable;
import net.sourceforge.plantuml.SkinParamUtils;
import net.sourceforge.plantuml.Url;
import net.sourceforge.plantuml.awt.geom.Dimension2D;
import net.sourceforge.plantuml.creole.CreoleMode;
import net.sourceforge.plantuml.cucadiagram.Bodier;
import net.sourceforge.plantuml.cucadiagram.BodierLikeClassOrObject;
import net.sourceforge.plantuml.cucadiagram.Display;
import net.sourceforge.plantuml.cucadiagram.EntityPortion;
import net.sourceforge.plantuml.cucadiagram.IEntity;
import net.sourceforge.plantuml.cucadiagram.IGroup;
import net.sourceforge.plantuml.cucadiagram.MethodsOrFieldsArea;
import net.sourceforge.plantuml.cucadiagram.PortionShower;
import net.sourceforge.plantuml.cucadiagram.Stereotype;
import net.sourceforge.plantuml.graphic.FontConfiguration;
import net.sourceforge.plantuml.graphic.HorizontalAlignment;
import net.sourceforge.plantuml.graphic.StringBounder;
import net.sourceforge.plantuml.graphic.TextBlock;
import net.sourceforge.plantuml.graphic.TextBlockEmpty;
import net.sourceforge.plantuml.graphic.color.ColorType;
import net.sourceforge.plantuml.style.PName;
import net.sourceforge.plantuml.style.SName;
import net.sourceforge.plantuml.style.Style;
import net.sourceforge.plantuml.style.StyleSignatureBasic;
import net.sourceforge.plantuml.svek.AbstractEntityImage;
import net.sourceforge.plantuml.svek.IEntityImage;
import net.sourceforge.plantuml.svek.PackageStyle;
import net.sourceforge.plantuml.svek.RoundedContainer;
import net.sourceforge.plantuml.svek.ShapeType;
import net.sourceforge.plantuml.ugraphic.Shadowable;
import net.sourceforge.plantuml.ugraphic.UGraphic;
import net.sourceforge.plantuml.ugraphic.UGroupType;
import net.sourceforge.plantuml.ugraphic.ULine;
import net.sourceforge.plantuml.ugraphic.URectangle;
import net.sourceforge.plantuml.ugraphic.UStroke;
import net.sourceforge.plantuml.ugraphic.UTranslate;
import net.sourceforge.plantuml.ugraphic.color.HColor;
import net.sourceforge.plantuml.ugraphic.color.HColors;

public class EntityImageRec extends AbstractEntityImage {
	final private EntityImageClassHeader header;

	final private TextBlock fields;
	final private Url url;
	final private double roundCorner;

	final private static int MIN_WIDTH = 50;
	final private static int MIN_HEIGHT = 40;

	final private LineConfigurable lineConfig;
    final private Dimension2D dimTotal;
    final private HColor borderColor;
    final private HColor backColor;

	public EntityImageRec(IEntity entity, ISkinParam skinParam, PortionShower portionShower) {
        this(entity, skinParam, null, null, null, portionShower);
    }

	public EntityImageRec(IEntity entity, ISkinParam skinParam,
                          Dimension2D dimTotal,
                          HColor borderColor, HColor backColor,
                          PortionShower portionShower) {
		super(entity, skinParam);
        this.dimTotal = dimTotal;
		this.lineConfig = entity;

		HColor borderColor0 = lineConfig.getColors().getColor(ColorType.LINE);
		if (borderColor0 == null) {
            borderColor0 = SkinParamUtils.getColor(getSkinParam(), getStereo(), ColorParam.classBorder);
		}
        if (borderColor0 != null) {
            this.borderColor = borderColor0;
        } else {
            this.borderColor = borderColor;
        }

        if (backColor == null) {
			backColor = getStyle().value(PName.BackGroundColor).asColor(getSkinParam().getThemeStyle(),
                                                                        getSkinParam().getIHtmlColorSet());
        }
        this.backColor = backColor;

		header = new EntityImageClassHeader(entity, getSkinParam(), portionShower);

        if (entity.isGroup() && (entity instanceof IGroup)) {
        	IGroup group = (IGroup) entity;
            switch (group.getGroupType()) {
            case STATE:
            case REC_USAGE:
                this.roundCorner = getStyle().value(PName.UsageRoundCorner).asDouble();
                break;
            default:
                this.roundCorner = getStyle().value(PName.RoundCorner).asDouble();
            	break;
            }
        } else {
            switch (entity.getLeafType()) {
            case USAGE:
            case REC_USAGE:
                this.roundCorner = getStyle().value(PName.UsageRoundCorner).asDouble();
                break;	
            default:
                this.roundCorner = getStyle().value(PName.RoundCorner).asDouble();
               	break;
            }
        }

		this.url = entity.getUrl99();

        Bodier bodier = entity.getBodier();
        Display list;
        if (bodier instanceof BodierLikeClassOrObject) {
            list = bodier.getFieldsToDisplay();
        } else {
            list = Display.empty();
        }
        final Stereotype stereotype = entity.getStereotype();
        this.fields = list.create8(FontConfiguration.create(getSkinParam(), FontParam.STATE_ATTRIBUTE, stereotype),
                                   HorizontalAlignment.LEFT, skinParam, CreoleMode.FULL, skinParam.wrapWidth());
	}

    private Dimension2D dimFields;

	public Dimension2D calculateDimension(StringBounder stringBounder) {
        this.dimFields = fields.calculateDimension(stringBounder);
        if (dimTotal != null) return dimTotal;
		final Dimension2D dimHeader = header.calculateDimension(stringBounder);
		final Dimension2D dim = Dimension2DDouble.mergeTB(dimHeader, dimFields);
		final Dimension2D result;
		if (dimFields.getHeight() == 0) {
			result = Dimension2DDouble.delta(dim, MARGIN);
		} else {
			result = Dimension2DDouble.delta(dim, MARGIN + MARGIN_LINE);
		}
		return Dimension2DDouble.atLeast(result, MIN_WIDTH, MIN_HEIGHT);
	}

	private void drawInternal(UGraphic ug) {
		final StringBounder stringBounder = ug.getStringBounder();
		final Dimension2D dimTotal = calculateDimension(stringBounder);

		final double widthTotal = dimTotal.getWidth();
		final double heightTotal = dimTotal.getHeight();

		final Dimension2D dimHeader = header.calculateDimension(stringBounder);

		ug = ug.apply(borderColor);

        if (backColor != null) {
            ug = ug.apply(backColor.bg());
        }

		HColor headerBackcolor = getEntity().getColors().getColor(ColorType.HEADER);
		if (headerBackcolor == null) {
			headerBackcolor = getStyle().value(PName.BackGroundColor)
                .asColor(getSkinParam().getThemeStyle(), getSkinParam().getIHtmlColorSet());
		}

		final UStroke stroke = getStroke();
		UGraphic ugHeader = ug;


		final Shadowable rect = new URectangle(widthTotal, heightTotal).rounded(roundCorner)
            .withCommentAndCodeLine(getEntity().getCodeGetName(), getEntity().getCodeLine());
		double shadow = getStyle().value(PName.Shadowing).asDouble();
        rect.setDeltaShadow(shadow);

        boolean headerLine = true;
		if (roundCorner == 0 && headerBackcolor != null && headerBackcolor.equals(backColor) == false) {
			ug.apply(stroke).draw(rect);
			final Shadowable rect2 = new URectangle(widthTotal, dimHeader.getHeight());
			rect2.setDeltaShadow(0);
			ugHeader = ugHeader.apply(headerBackcolor.bg());
			ugHeader.apply(stroke).draw(rect2);
            headerLine = false;
		} else if (roundCorner != 0 && headerBackcolor != null && headerBackcolor.equals(backColor) == false) {
			ug.apply(stroke).draw(rect);
			final Shadowable rect2 = new URectangle(widthTotal, dimHeader.getHeight()).rounded(roundCorner);
			final URectangle rect3 = new URectangle(widthTotal, roundCorner / 2);
			rect2.setDeltaShadow(0);
			rect3.setDeltaShadow(0);
			ugHeader = ugHeader.apply(headerBackcolor.bg()).apply(headerBackcolor);
			ugHeader.apply(stroke).draw(rect2);
			ugHeader.apply(stroke).apply(UTranslate.dy(dimHeader.getHeight() - rect3.getHeight())).draw(rect3);
			rect.setDeltaShadow(0);
			ug.apply(stroke).apply(HColors.generalBackground().bg()).draw(rect);
		} else {
			ug.apply(stroke).draw(rect);
		}
		header.drawU(ugHeader, widthTotal, dimHeader.getHeight());

        final double xFields = MARGIN;
        final double yFields = dimHeader.getHeight() + MARGIN_LINE / 2;
        if (getEntity().isGroup()) {
            if (dimFields.getHeight() > 0) {
                final double yLine = yFields + dimFields.getHeight() + MARGIN_LINE / 2;
                ug.apply(UTranslate.dy(yLine)).draw(ULine.hline(widthTotal));
            }
        } else if (dimFields.getHeight() == 0) {
            headerLine = false;
        }
        if (headerLine) {
            ug.apply(UTranslate.dy(dimHeader.getHeight())).draw(ULine.hline(widthTotal));
        }
        fields.drawU(ug.apply(new UTranslate(xFields, yFields)));
    }

	final public void drawU(UGraphic ug) {
		ug.startGroup(Collections.singletonMap(UGroupType.CLASS, getEntity().getIdent().toString(".")));
		if (url != null) {
			ug.startUrl(url);
		}

		drawInternal(ug);

		if (url != null) {
			ug.closeUrl();
		}
		ug.closeGroup();
	}

	private Style getStyle() {
		return StyleSignatureBasic.of(SName.root, SName.element, SName.sysml2Diagram, SName.class_) //
				.withTOBECHANGED(getEntity().getStereotype()) //
				.with(getEntity().getStereostyles()) //
				.getMergedStyle(getSkinParam().getCurrentStyleBuilder());
	}

	private UStroke getStroke() {
		UStroke stroke = lineConfig.getColors().getSpecificLineStroke();
		if (stroke == null) {
			stroke = new UStroke(1.5);
		}
		return stroke;
	}

	public ShapeType getShapeType() {
		return ShapeType.ROUND_RECTANGLE;
	}

    public static void drawPackageStyle(UGraphic ug,
                                        PackageStyle packageStyle,
                                        IGroup group,
                                        ISkinParam skinParam,
                                        HColor borderColor,
                                        double minX,
                                        double minY,
                                        double maxX,
                                        double maxY,
                                        double xTitle,
                                        double yTitle,
                                        TextBlock ztitle,
                                        TextBlock zstereo) {
        EntityImageRec e = new EntityImageRec(group, skinParam,
                                              new Dimension2DDouble(maxX - minX, maxY - minY),
                                              borderColor,
                                              skinParam.getBackgroundColor(),
                                              new PortionShower() {
                                                  public boolean showPortion(EntityPortion portion, IEntity entity) {
                                                      return true;
                                                  }
                                              });
        e.drawInternal(ug.apply(new UTranslate(minX, minY)));
    }

	private static TextBlock getTextBlockAttribute(IGroup group, ISkinParam skinParam) {
		final TextBlock tb;
		final Display members = group.getBodier().getFieldsToDisplay();
		if (members.size() == 0) {
			tb = new TextBlockEmpty();
		} else {
			tb = new MethodsOrFieldsArea(members, skinParam, null, null);
		}
		return tb;
	}

    public static void drawPackageStyle0(UGraphic ug,
                                         PackageStyle packageStyle,
                                         IGroup group,
                                         ISkinParam skinParam,
                                         HColor borderColor,
                                         double minX,
                                         double minY,
                                         double maxX,
                                         double maxY,
                                         double xTitle,
                                         double yTitle,
                                         TextBlock ztitle,
                                         TextBlock zstereo,
                                         double rounded,
                                         double shadowing) {
        UStroke stroke = group.getColors().getSpecificLineStroke();
        if (stroke == null) {
            stroke = new UStroke(1.5);
        }
        if (group.getColors().getColor(ColorType.LINE) != null) {
            borderColor = group.getColors().getColor(ColorType.LINE);
        }

		final Dimension2D total = new Dimension2DDouble(maxX - minX, maxY - minY);
		final double suppY;
		if (ztitle == null) {
			suppY = 0;
		} else {
			suppY = ztitle.calculateDimension(ug.getStringBounder()).getHeight() + IEntityImage.MARGIN
					+ IEntityImage.MARGIN_LINE;
		}

        Stereotype stereotype = group.getStereotype();
		HColor backColor = group.getColors().getColor(ColorType.BACK);
		if (backColor == null) {
            backColor = SkinParamUtils.getColor(skinParam, stereotype, ColorParam.classBackground);
		}
		HColor headerBackcolor = group.getColors().getColor(ColorType.HEADER);
		if (headerBackcolor == null) {
            headerBackcolor = skinParam.getHtmlColor(ColorParam.recHeaderBackground, stereotype, false);
            if (headerBackcolor == null) {
            	headerBackcolor = backColor;
            }
		}

		final TextBlock attribute = getTextBlockAttribute(group, skinParam);
		final double attributeHeight = attribute.calculateDimension(ug.getStringBounder()).getHeight();
		final RoundedContainer r =
            new RoundedContainer(total, suppY,
                                 attributeHeight + (attributeHeight > 0 ? IEntityImage.MARGIN : 0),
                                 borderColor, headerBackcolor,
                                 backColor, stroke,
                                 rounded, shadowing);
		r.drawU(ug.apply(new UTranslate(minX, minY)));

		if (ztitle != null) {
			ztitle.drawU(ug.apply(new UTranslate(xTitle, yTitle)));
		}

		if (attributeHeight > 0) {
			attribute.drawU(
					ug.apply(new UTranslate(minX + IEntityImage.MARGIN, minY + suppY + IEntityImage.MARGIN / 2.0)));
		}

		// final Stereotype stereotype = group.getStereotype();
   }
}
