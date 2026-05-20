package io.github.oreotrollturbo.crusalisutils;

import io.github.oreotrollturbo.crusalisutils.clothconfig.ModConfig;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;


public class UpdateCheckScreen extends Screen {
    private ButtonWidget button1;
    private ButtonWidget button2;
    private CheckboxWidget checkbox;

    public UpdateCheckScreen() {
        super(Text.literal("Startup Screen"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        // Checkbox
        this.checkbox = CheckboxWidget.builder(Text.literal("Don't show me again"), this.textRenderer)
                .pos(centerX - 60, centerY - 10) //75
                .checked(false)
                .callback((widget, checked) -> {
                    //on toggle logic
                })
                .build();
        this.addDrawableChild(checkbox);

        // Button 1
        this.button1 = ButtonWidget.builder(Text.literal("Take me to the downloads!"), btn -> {
            Util.getOperatingSystem().open("https://modrinth.com/mod/crusalis-utils/versions");
            close();
        }).dimensions(centerX + 20, centerY + 40, 150, 20).build();
        this.addDrawableChild(button1);

        // Button 2
        this.button2 = ButtonWidget.builder(Text.literal("Close"), btn -> {
            this.close(); // Close the screen
        }).dimensions(centerX - 170, centerY + 40, 150, 20).build();
        this.addDrawableChild(button2);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false; // Prevent closing with ESC
    }

    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(null); // Return to game
            if (this.checkbox.isChecked()) {
                ModConfig config = AutoConfig.getConfigHolder(ModConfig.class).getConfig();

                config.showUpdateScreen = false;
                AutoConfig.getConfigHolder(ModConfig.class).save();
            }
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        // Draw the background and widgets as usual
        //this.renderBackground(context,0,0,0);

        // Draw all buttons, checkboxes, etc.
        super.render(context, mouseX, mouseY, delta);

        // Draw text centered above checkbox
        int centerX = this.width / 2;
        int y = this.height / 2 - 70;

        String message = "Crusalis utils is not up to date";
        String messageYellow = "Latest version is: " + CrusalisUtils.latestVersion;

        // Use TextRenderer to draw text on screen
        context.drawCenteredTextWithShadow(this.textRenderer, message, centerX, y - 20, 0xFFFFFF);//White
        context.drawCenteredTextWithShadow(this.textRenderer, messageYellow, centerX, y, 0xFFFF00);//Yellow
    }
}
