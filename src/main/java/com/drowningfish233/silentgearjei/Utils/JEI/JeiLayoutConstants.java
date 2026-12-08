package com.drowningfish233.silentgearjei.Utils.JEI;

import com.drowningfish233.silentgearjei.Config;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class JeiLayoutConstants {
    private static final Logger LOGGER = LogManager.getLogger();

    public static int CATEGORY_WIDTH = 196;
    public static int CATEGORY_HEIGHT = 192;

    public static int HEADER_X = 4;
    public static int HEADER_Y = 4;
    public static int HEADER_WIDTH = 188;
    public static int HEADER_HEIGHT = 44;
    public static int HEADER_SLOT_X = 13;
    public static int HEADER_SLOT_Y = 18;
    public static int HEADER_TEXT_X = 36;
    public static int HEADER_TEXT_WIDTH = 150;
    public static int HEADER_TITLE_Y = 9;
    public static int HEADER_ID_Y = 21;
    public static int HEADER_TYPE_Y = 33;
    public static int HEADER_LEVEL_Y = 33;

    public static int CONTENT_X = 4;
    public static int CONTENT_Y = 52;
    public static int CONTENT_WIDTH = 188;
    public static int CONTENT_HEIGHT = 136;

    public static int PANEL_BORDER_INSET = 2;
    public static int PANEL_FILL_INSET = 3;

    public static int VIEWPORT_X = 7;
    public static int VIEWPORT_Y = 55;
    public static int VIEWPORT_WIDTH = 182;
    public static int VIEWPORT_HEIGHT = 130;

    public static int TEXT_LEFT_PAD = 2;
    public static int TEXT_WIDTH = 162;
    public static int LINE_HEIGHT = 10;
    public static int SECTION_GAP = 6;
    public static int CONTENT_BOTTOM_PADDING = 4;

    public static int TRAITS_TEXT_LEFT = 8;
    public static int TRAITS_SECTION_TITLE_Y = 56;
    public static int TRAITS_DESCRIPTION_Y = 68;

    public static int SCROLLBAR_WIDTH = 14;
    public static int SCROLLBAR_ARROW_HEIGHT = 11;
    public static int SCROLLBAR_MIN_MARKER = 14;

    public static float WHEEL_SCROLL_STEP = 24.0F;
    public static float ARROW_SCROLL_STEP = 18.0F;

    public static int PAGE_BACKGROUND = 0xFFB6B6B6;
    public static int PANEL_BORDER_DARK = 0xFF373737;
    public static int PANEL_BORDER_LIGHT = 0xFFFFFFFF;
    public static int PANEL_FILL = 0xFFC6C6C6;
    public static int COLOR_TITLE = 0xFF2B2B2B;
    public static int COLOR_META_LABEL = 0xFF6B6B6B;
    public static int COLOR_META_VALUE = 0xFF3F3F3F;
    public static int COLOR_SECTION = 0xFF2B2B2B;
    public static int COLOR_LABEL = 0xFF5E5E5E;
    public static int COLOR_VALUE = 0xFF333333;
    public static int COLOR_BULLET = 0xFF7A7A7A;
    public static int COLOR_POSITIVE = 0xFF2E7D32;
    public static int COLOR_NEGATIVE = 0xFFA0392C;
    public static int COLOR_EMPTY = 0xFF8A8A8A;

    private JeiLayoutConstants() {
    }

    public static void init() {
        Config.Client config = Config.CLIENT;

        CATEGORY_WIDTH = config.pageWidth.get();
        CATEGORY_HEIGHT = config.pageHeight.get();

        HEADER_X = config.headerX.get();
        HEADER_Y = config.headerY.get();
        HEADER_WIDTH = config.headerWidth.get();
        HEADER_HEIGHT = config.headerHeight.get();
        HEADER_SLOT_X = config.headerSlotX.get();
        HEADER_SLOT_Y = config.headerSlotY.get();
        HEADER_TEXT_X = config.headerTextX.get();
        HEADER_TEXT_WIDTH = config.headerTitleWidth.get();
        HEADER_TITLE_Y = config.headerTitleY.get();
        HEADER_ID_Y = config.headerMeta1Y.get();
        HEADER_TYPE_Y = config.headerMeta2Y.get();
        HEADER_LEVEL_Y = config.headerMeta2Y.get();

        CONTENT_X = config.contentX.get();
        CONTENT_Y = config.contentY.get();
        CONTENT_WIDTH = config.contentWidth.get();
        CONTENT_HEIGHT = config.contentHeight.get();

        SCROLLBAR_WIDTH = config.scrollbarWidth.get();

        VIEWPORT_X = CONTENT_X + PANEL_FILL_INSET;
        VIEWPORT_Y = CONTENT_Y + PANEL_FILL_INSET;
        VIEWPORT_WIDTH = CONTENT_WIDTH - 2 * PANEL_FILL_INSET;
        VIEWPORT_HEIGHT = CONTENT_HEIGHT - 2 * PANEL_FILL_INSET;

        TEXT_LEFT_PAD = config.scrollTextPad.get();
        TEXT_WIDTH = config.wrapWidth.get();
        LINE_HEIGHT = config.lineHeight.get();
        SECTION_GAP = config.sectionGap.get();
        CONTENT_BOTTOM_PADDING = config.bottomPadding.get();

        TRAITS_TEXT_LEFT = config.textInset.get();
        TRAITS_SECTION_TITLE_Y = CONTENT_Y + 4;
        TRAITS_DESCRIPTION_Y = TRAITS_SECTION_TITLE_Y + 12;

        SCROLLBAR_ARROW_HEIGHT = config.arrowHeight.get();
        SCROLLBAR_MIN_MARKER = config.minMarker.get();
        WHEEL_SCROLL_STEP = config.wheelStep.get().floatValue();
        ARROW_SCROLL_STEP = config.arrowStep.get().floatValue();

        PAGE_BACKGROUND = parseColor(config.colorPageBackground.get(), PAGE_BACKGROUND);
        PANEL_BORDER_DARK = parseColor(config.colorPanelBorderDark.get(), PANEL_BORDER_DARK);
        PANEL_BORDER_LIGHT = parseColor(config.colorPanelBorderLight.get(), PANEL_BORDER_LIGHT);
        PANEL_FILL = parseColor(config.colorPanelFill.get(), PANEL_FILL);
        COLOR_TITLE = parseColor(config.colorTitle.get(), COLOR_TITLE);
        COLOR_META_LABEL = parseColor(config.colorMetaLabel.get(), COLOR_META_LABEL);
        COLOR_META_VALUE = parseColor(config.colorMetaValue.get(), COLOR_META_VALUE);
        COLOR_SECTION = parseColor(config.colorSection.get(), COLOR_SECTION);
        COLOR_LABEL = parseColor(config.colorLabel.get(), COLOR_LABEL);
        COLOR_VALUE = parseColor(config.colorValue.get(), COLOR_VALUE);
        COLOR_BULLET = parseColor(config.colorBullet.get(), COLOR_BULLET);
        COLOR_POSITIVE = parseColor(config.colorPositive.get(), COLOR_POSITIVE);
        COLOR_NEGATIVE = parseColor(config.colorNegative.get(), COLOR_NEGATIVE);
        COLOR_EMPTY = parseColor(config.colorEmpty.get(), COLOR_EMPTY);

        LOGGER.debug("JEI layout initialised: page {}x{}", CATEGORY_WIDTH, CATEGORY_HEIGHT);
    }

    private static int parseColor(String colorStr, int defaultValue) {
        try {
            String value = colorStr.trim();
            if (value.startsWith("0x") || value.startsWith("0X")) {
                return Integer.parseUnsignedInt(value.substring(2), 16);
            } else if (value.startsWith("#")) {
                int rgb = Integer.parseUnsignedInt(value.substring(1), 16);
                return 0xFF000000 | rgb;
            } else {
                return Integer.parseUnsignedInt(value, 16);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to parse color: {}, using default: {}", colorStr, defaultValue);
            return defaultValue;
        }
    }
}
