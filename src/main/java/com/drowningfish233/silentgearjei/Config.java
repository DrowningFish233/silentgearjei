package com.drowningfish233.silentgearjei;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    public static final ModConfigSpec CLIENT_SPEC;
    public static final Client CLIENT;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        CLIENT = new Client(builder);
        CLIENT_SPEC = builder.build();
    }

    private Config() {
    }

    public static final class Client {
        public final ModConfigSpec.IntValue pageWidth;
        public final ModConfigSpec.IntValue pageHeight;

        public final ModConfigSpec.IntValue headerX;
        public final ModConfigSpec.IntValue headerY;
        public final ModConfigSpec.IntValue headerWidth;
        public final ModConfigSpec.IntValue headerHeight;
        public final ModConfigSpec.IntValue headerSlotX;
        public final ModConfigSpec.IntValue headerSlotY;
        public final ModConfigSpec.IntValue headerTextX;
        public final ModConfigSpec.IntValue headerTitleWidth;
        public final ModConfigSpec.IntValue headerTitleY;
        public final ModConfigSpec.IntValue headerMeta1Y;
        public final ModConfigSpec.IntValue headerMeta2Y;

        public final ModConfigSpec.IntValue contentX;
        public final ModConfigSpec.IntValue contentY;
        public final ModConfigSpec.IntValue contentWidth;
        public final ModConfigSpec.IntValue contentHeight;
        public final ModConfigSpec.IntValue textInset;
        public final ModConfigSpec.IntValue scrollTextPad;
        public final ModConfigSpec.IntValue wrapWidth;
        public final ModConfigSpec.IntValue lineHeight;
        public final ModConfigSpec.IntValue sectionGap;
        public final ModConfigSpec.IntValue bottomPadding;

        public final ModConfigSpec.IntValue scrollbarWidth;
        public final ModConfigSpec.IntValue arrowHeight;
        public final ModConfigSpec.IntValue minMarker;
        public final ModConfigSpec.DoubleValue wheelStep;
        public final ModConfigSpec.DoubleValue arrowStep;

        public final ModConfigSpec.ConfigValue<String> colorPageBackground;
        public final ModConfigSpec.ConfigValue<String> colorPanelBorderDark;
        public final ModConfigSpec.ConfigValue<String> colorPanelBorderLight;
        public final ModConfigSpec.ConfigValue<String> colorPanelFill;
        public final ModConfigSpec.ConfigValue<String> colorTitle;
        public final ModConfigSpec.ConfigValue<String> colorMetaLabel;
        public final ModConfigSpec.ConfigValue<String> colorMetaValue;
        public final ModConfigSpec.ConfigValue<String> colorSection;
        public final ModConfigSpec.ConfigValue<String> colorLabel;
        public final ModConfigSpec.ConfigValue<String> colorValue;
        public final ModConfigSpec.ConfigValue<String> colorBullet;
        public final ModConfigSpec.ConfigValue<String> colorPositive;
        public final ModConfigSpec.ConfigValue<String> colorNegative;
        public final ModConfigSpec.ConfigValue<String> colorEmpty;

        public final ModConfigSpec.BooleanValue enableSearchTerms;
        public final ModConfigSpec.BooleanValue requireAdvancedTooltips;
        public final ModConfigSpec.BooleanValue enableTraitSearch;
        public final ModConfigSpec.BooleanValue enablePartTypeSearch;

        Client(ModConfigSpec.Builder builder) {
            builder.comment("Size of the JEI page.")
                    .push("page");
            pageWidth = builder
                    .comment("Width of the recipe page in pixels.")
                    .defineInRange("pageWidth", 196, 100, 400);
            pageHeight = builder
                    .comment("Height of the recipe page in pixels.")
                    .defineInRange("pageHeight", 192, 100, 400);
            builder.pop();

            builder.comment("Header panel with the icon, name and ID/type lines.")
                    .push("header");
            headerX = builder
                    .comment("Horizontal position of the header panel.")
                    .defineInRange("headerX", 4, 0, 200);
            headerY = builder
                    .comment("Vertical position of the header panel.")
                    .defineInRange("headerY", 4, 0, 200);
            headerWidth = builder
                    .comment("Width of the header panel.")
                    .defineInRange("headerWidth", 188, 20, 400);
            headerHeight = builder
                    .comment("Height of the header panel.")
                    .defineInRange("headerHeight", 44, 16, 200);
            headerSlotX = builder
                    .comment("Horizontal position of the icon slot.")
                    .defineInRange("headerSlotX", 13, 0, 200);
            headerSlotY = builder
                    .comment("Vertical position of the icon slot.")
                    .defineInRange("headerSlotY", 18, 0, 200);
            headerTextX = builder
                    .comment("Horizontal position where the header text starts.")
                    .defineInRange("headerTextX", 36, 0, 200);
            headerTitleWidth = builder
                    .comment("Maximum width of the name before it is shortened.")
                    .defineInRange("headerTitleWidth", 150, 10, 400);
            headerTitleY = builder
                    .comment("Vertical position of the name line.")
                    .defineInRange("headerTitleY", 9, 0, 200);
            headerMeta1Y = builder
                    .comment("Vertical position of the first info line (ID).")
                    .defineInRange("headerMeta1Y", 21, 0, 200);
            headerMeta2Y = builder
                    .comment("Vertical position of the second info line (type or max level).")
                    .defineInRange("headerMeta2Y", 33, 0, 200);
            builder.pop();

            builder.comment("Content panel that holds the scrollable text.")
                    .push("content");
            contentX = builder
                    .comment("Horizontal position of the content panel.")
                    .defineInRange("contentX", 4, 0, 200);
            contentY = builder
                    .comment("Vertical position of the content panel.")
                    .defineInRange("contentY", 52, 0, 300);
            contentWidth = builder
                    .comment("Width of the content panel.")
                    .defineInRange("contentWidth", 188, 20, 400);
            contentHeight = builder
                    .comment("Height of the content panel.")
                    .defineInRange("contentHeight", 136, 20, 400);
            textInset = builder
                    .comment("Left inset of the trait description text.")
                    .defineInRange("textInset", 8, 0, 100);
            scrollTextPad = builder
                    .comment("Left padding of the scrolled material text.")
                    .defineInRange("scrollTextPad", 2, 0, 100);
            wrapWidth = builder
                    .comment("Width used when wrapping long text lines.")
                    .defineInRange("wrapWidth", 162, 20, 400);
            lineHeight = builder
                    .comment("Height of each text line.")
                    .defineInRange("lineHeight", 10, 5, 30);
            sectionGap = builder
                    .comment("Extra space inserted before a section title.")
                    .defineInRange("sectionGap", 6, 0, 40);
            bottomPadding = builder
                    .comment("Empty space kept at the bottom of the content panel.")
                    .defineInRange("bottomPadding", 4, 0, 40);
            builder.pop();

            builder.comment("Scrollbar on the right side of the content panel.")
                    .push("scrollbar");
            scrollbarWidth = builder
                    .comment("Width of the scrollbar.")
                    .defineInRange("scrollbarWidth", 14, 6, 40);
            arrowHeight = builder
                    .comment("Height of the up and down arrow buttons.")
                    .defineInRange("arrowHeight", 11, 0, 40);
            minMarker = builder
                    .comment("Minimum height of the draggable scrollbar marker.")
                    .defineInRange("minMarker", 14, 4, 100);
            wheelStep = builder
                    .comment("Pixels scrolled with one mouse wheel notch.")
                    .defineInRange("wheelStep", 24.0, 1.0, 200.0);
            arrowStep = builder
                    .comment("Pixels scrolled with one arrow button click.")
                    .defineInRange("arrowStep", 18.0, 1.0, 200.0);
            builder.pop();

            builder.comment("Colors used by the JEI pages. Format: 0xAARRGGBB or #RRGGBB.")
                    .push("colors");
            colorPageBackground = color(builder, "colorPageBackground",
                    "Background color of the whole page.", "0xFFB6B6B6");
            colorPanelBorderDark = color(builder, "colorPanelBorderDark",
                    "Outer border color of the panels.", "0xFF373737");
            colorPanelBorderLight = color(builder, "colorPanelBorderLight",
                    "Inner highlight border color of the panels.", "0xFFFFFFFF");
            colorPanelFill = color(builder, "colorPanelFill",
                    "Fill color of the panels.", "0xFFC6C6C6");
            colorTitle = color(builder, "colorTitle",
                    "Color of names and section titles.", "0xFF2B2B2B");
            colorMetaLabel = color(builder, "colorMetaLabel",
                    "Color of the small labels in the header.", "0xFF6B6B6B");
            colorMetaValue = color(builder, "colorMetaValue",
                    "Color of the values next to the header labels.", "0xFF3F3F3F");
            colorSection = color(builder, "colorSection",
                    "Color of section titles in the content panel.", "0xFF2B2B2B");
            colorLabel = color(builder, "colorLabel",
                    "Color of property labels.", "0xFF5E5E5E");
            colorValue = color(builder, "colorValue",
                    "Color of property values.", "0xFF333333");
            colorBullet = color(builder, "colorBullet",
                    "Color of the bullet points.", "0xFF7A7A7A");
            colorPositive = color(builder, "colorPositive",
                    "Color of positive numbers.", "0xFF2E7D32");
            colorNegative = color(builder, "colorNegative",
                    "Color of negative numbers.", "0xFFA0392C");
            colorEmpty = color(builder, "colorEmpty",
                    "Color of placeholder text.", "0xFF8A8A8A");
            builder.pop();

            builder.comment("Adds trait and part type names to the JEI search index.")
                    .push("search_terms");
            enableSearchTerms = builder
                    .comment("Adds trait and part type names as search terms to JEI.",
                            "Disabled by default, because enabling it may crash when another mod uses Fabric API.")
                    .define("enableSearchTerms", false);
            requireAdvancedTooltips = builder
                    .comment("Only adds search terms while advanced tooltips are shown (F3+H).")
                    .define("requireAdvancedTooltips", true);
            enableTraitSearch = builder
                    .comment("Adds trait names as search terms.")
                    .define("enableTraitSearch", true);
            enablePartTypeSearch = builder
                    .comment("Adds part type names as search terms.")
                    .define("enablePartTypeSearch", true);
            builder.pop();
        }

        private static ModConfigSpec.ConfigValue<String> color(ModConfigSpec.Builder builder,
                                                               String path, String comment, String defaultValue) {
            return builder.comment(comment).define(path, defaultValue);
        }
    }
}
