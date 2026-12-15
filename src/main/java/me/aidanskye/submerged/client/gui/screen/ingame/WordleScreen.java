package me.aidanskye.submerged.client.gui.screen.ingame;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.gui.TimeRenderer;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import me.aidanskye.submerged.Submerged;
import me.aidanskye.submerged.cca.SubmergedPlayerWordleComponent;
import me.aidanskye.submerged.cca.SubmergedPlayerWordleComponent.GuessType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.LayoutWidget;
import net.minecraft.client.gui.widget.PressableWidget;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector2i;

import java.util.HashMap;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
public class WordleScreen extends Screen {
    public static final Identifier BACKGROUND_TEXTURE = Submerged.id("textures/gui/container/wordle.png");
    public static final int backgroundWidth = 192;
    public static final int backgroundHeight = 245;
    public int x;
    public int y;

    public static TimeRenderer.TimeNumberRenderer timeRenderer = new TimeRenderer.TimeNumberRenderer();
    public static float timeOffsetDelta = 0f;

    private static final String KEYBOARD = "QWERTYUIOPASDFGHJKLZXCVBNM";

    public ClientPlayerEntity player;

    public String[] guesses = new String[6];
    private GuessType[][] guessTypes = new GuessType[6][5];
    private HashMap<Character, GuessType> keyboardGuessTypes = new HashMap<>();
    public int currentGuess = 0;

    public long invalidGuess = 0;
    public long guessAnimation = 0;
    public int guessAnimationLength = 1750; //1750
    public int guessAnimationRow = 0;

    String DEBUG = "";

    public WordleScreen() {
        super(Text.literal("Wordle"));
    }

    public void invalidGuess() {
        this.invalidGuess = System.currentTimeMillis();
    }

    @Override
    protected void init() {
        super.init();
        this.x = (this.width - backgroundWidth) / 2;
        this.y = (this.height - backgroundHeight) / 2;
        if (this.client == null) return;
        if (this.client.player == null) return;
        player = this.client.player;

        SubmergedPlayerWordleComponent wordle = SubmergedPlayerWordleComponent.KEY.get(player);
        guesses = wordle.getGuesses();
        guessTypes = wordle.guessTypes.clone();
        currentGuess = wordle.getCurrentGuess();

        keyboardGuessTypes = computeKeyboardGuessTypes(guesses, guessTypes);

        int buttonX = 12;
        int buttonY = 184;
        int letter = 0;
        for (int i = 0; i < KEYBOARD.length(); i++) { //keyboard
            if (i == 10) { //row 2
                buttonX = 20;
                buttonY = 201;
            } else if (i == 19) { //row 3
                buttonX = 37;
                buttonY = 218;
            }

            String currentLetter = String.valueOf(KEYBOARD.charAt(letter++));

            KeyboardButton button = new KeyboardButton(x+buttonX, y+buttonY, currentLetter);

            //update from component

            this.addDrawableChild(button);

            buttonX += 15 + 2; //size+spacing
        }

        int slotX = 17;
        int slotY = 17;
        for (int i = 0; i < 6; i++) { //guess slots
            for (int j = 0; j < 5; j++) {
                GuessSlot guessSlot = new GuessSlot(x+slotX, y+slotY, i, j);
                this.addDrawable(guessSlot);

                //update from component

                slotX += 25 + 8; //size+horizontal spacing
            }
            slotX = 17;
            slotY += 25 + 2; //size+vertical spacing
        }

        EnterButton enter = new EnterButton(x+13, y+218);

        BackspaceButton backspace = new BackspaceButton(x+156, y+218);

        this.addDrawableChild(enter);
        this.addDrawableChild(backspace);
    }

    protected void drawBackground(@NotNull DrawContext context, int mouseX, int mouseY, float delta) {
        context.drawTexture(BACKGROUND_TEXTURE, this.x, this.y, 0, 0, 0, backgroundWidth, backgroundHeight, 512, 512);
    }

    protected void drawGuessSlot(@NotNull DrawContext context, int x, int y, GuessType type) {
        context.drawTexture(BACKGROUND_TEXTURE, x, y, 0, 192, 25*type.ordinal(), 25, 25, 512, 512);
    }
    protected void drawGuessSlot(@NotNull DrawContext context, int x, int y, int z, GuessType type) {
        context.drawTexture(BACKGROUND_TEXTURE, x, y, z, 192, 25*type.ordinal(), 25, 25, 512, 512);
    }

    protected void drawKeyboardButton(@NotNull DrawContext context, int x, int y, GuessType type) {
        context.drawTexture(BACKGROUND_TEXTURE, x, y, 0, 217, 15*type.ordinal(), 15, 15, 512, 512);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderInGameBackground(context);
        drawBackground(context, mouseX, mouseY, delta);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        SubmergedPlayerWordleComponent wordle = SubmergedPlayerWordleComponent.KEY.get(player);
        int time = wordle.getTime();
        //timer rendering code
        if (Math.abs(timeRenderer.getTarget() - time) > 10) timeOffsetDelta = time > timeRenderer.getTarget() ? .6f : -.6f;
        if (time < GameConstants.getInTicks(0, 45) && !wordle.isSpectatorGame) {
            timeOffsetDelta = -0.9f;
        } else {
            timeOffsetDelta = MathHelper.lerp(delta / 16, timeOffsetDelta, 0f);
        }
        timeRenderer.setTarget(time);
        float r = timeOffsetDelta > 0 ? 1f - timeOffsetDelta : 1f;
        float g = timeOffsetDelta < 0 ? 1f + timeOffsetDelta : 1f;
        float b = 1f - Math.abs(timeOffsetDelta);
        int color = MathHelper.packRgb(r, g, b) | 0xFF000000;
        //timer rendering code

        context.getMatrices().push();
        context.getMatrices().translate((double) width/2+((double) backgroundWidth/2)-24, (double) height/2-((double) backgroundHeight/2)-8, 0);
        timeRenderer.render(textRenderer, context, 0, 0, color, delta);
        if (time < GameConstants.getInTicks(0, 30) && GameFunctions.isPlayerAliveAndSurvival(player) && GameWorldComponent.KEY.get(player.getWorld()).isRunning()) {
            context.getMatrices().push();
            context.getMatrices().translate(23, 0, 0);
            context.drawTextWithShadow(textRenderer, Text.literal(" ").append(Text.translatable("gui.label.submerged.wordle.death_notif")), 0, 0, color);
            context.getMatrices().pop();
        }
        context.getMatrices().pop();
    }

    public GuessType getGuessTypeForSlot(int row, int column) {
        return guessTypes[row][column];
    }

    public void setGuessTypeForSlot(int row, int column, GuessType guessType) {
        guessTypes[row][column] = guessType;
    }

    public boolean isGuessTypeUnset(GuessType guessType) {
        return guessType == null || guessType == GuessType.EMPTY;
    }

    public double getTextShake(int row) {
        if (row != currentGuess) return 0;
        long currentTime = System.currentTimeMillis();
        long timeSince = currentTime - invalidGuess;

        if (timeSince > 500) return 0;

        //there's probably a better way to do this, but this works
        if (timeSince <= 100) return MathHelper.lerp((double) timeSince/100, 0, -1.5);
        if (timeSince <= 200) return MathHelper.lerp((double) (timeSince-100)/100, -1.5, 2.5);
        if (timeSince <= 300) return MathHelper.lerp((double) (timeSince-200)/100, 2.5, -2.5);
        if (timeSince <= 400) return MathHelper.lerp((double) (timeSince-300)/100, -2.5, 1.5);
        return MathHelper.lerp((double) (timeSince-400)/100, 1.5, 0);
    }

    private boolean pendingKeyboardUpdate = false;

    //flippy flippy
    public float guessAnimation(int row, int letterIndex, GuessSlot slot) {
        if (row != guessAnimationRow) return 1;
        long offset = System.currentTimeMillis() - guessAnimation;
        int animationLength = guessAnimationLength/5;
        if (offset <= (long) animationLength * (letterIndex+1) && offset > (long) animationLength * letterIndex) { //lowk I can't do math rn, mb if this looks like shit
            if (letterIndex == 4) {
                pendingKeyboardUpdate = true;
            }
            int progress = Math.toIntExact(offset - (long) animationLength * letterIndex);
            float progressDelta = (float) progress / animationLength;
            if (progressDelta < 0.5) {
                return MathHelper.lerp(progressDelta*2, 1f, 0f);
            }
            SubmergedPlayerWordleComponent wordle = SubmergedPlayerWordleComponent.KEY.get(player);
            if (isGuessTypeUnset(getGuessTypeForSlot(slot.gridPosition.y, slot.gridPosition.x)) && !isGuessTypeUnset(wordle.guessTypes[slot.gridPosition.y][slot.gridPosition.x])) {
                setGuessTypeForSlot(slot.gridPosition.y, slot.gridPosition.x, wordle.guessTypes[slot.gridPosition.y][slot.gridPosition.x]);
            }
            return MathHelper.lerp((progressDelta-0.5f)*2, 0f, 1f);
        } else if (letterIndex == 4 && pendingKeyboardUpdate) {
            pendingKeyboardUpdate = false;
            this.keyboardGuessTypes = computeKeyboardGuessTypes(this.guesses, this.guessTypes);
        }
        return 1; //by default return the normal height
    }

    public void playGuessAnimation() {
        this.guessAnimationRow = currentGuess;
        this.guessAnimation = System.currentTimeMillis();
        this.currentGuess = SubmergedPlayerWordleComponent.KEY.get(player).getCurrentGuess();
    }

    public boolean isGuessAnimationPlaying() {
        return System.currentTimeMillis() - guessAnimation < guessAnimationLength;
    }

    public static HashMap<Character, GuessType> computeKeyboardGuessTypes(String[] guesses, GuessType[][] guessTypes) {
        HashMap<Character, GuessType> output = new HashMap<>();
        for (int i = 0; i < guesses.length; i++) {
            String guess = guesses[i];
            if (guess == null || guess.length() < 5) {
                break;
            }
            if (guessTypes == null || guessTypes.length <= i) {
                break;
            }
            GuessType[] types = guessTypes[i];
            if (types == null || types.length < guess.length()) {
                break;
            }
            for (int j = 0; j < types.length; j++) {
                GuessType type = types[j];
                Character chr = guess.charAt(j);
                if (output.containsKey(chr)) {
                    GuessType prev = output.get(chr);
                    if (prev == GuessType.CORRECT || (prev == GuessType.SEMI_CORRECT && type != GuessType.CORRECT)) {
                        continue;
                    }
                }
                output.put(chr, type);
            }
        }
        return output;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (String.valueOf(chr).matches("[a-zA-z]+")) {
            if (isGuessAnimationPlaying()) return false;
            if (SubmergedPlayerWordleComponent.KEY.get(player).solved) return false;
            if (currentGuess >= guesses.length) return false;

            String guess = guesses[currentGuess];
            guess = guess == null ? "" : guess;
            if (guess.length() >= 5) return false;

            guesses[currentGuess] = guess.concat(String.valueOf(chr).toUpperCase());
        }
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (isGuessAnimationPlaying()) return false;
        DEBUG = String.valueOf(keyCode);
        switch (keyCode) {
            case 259: //backspace
                if (isGuessAnimationPlaying()) return false;
                if (SubmergedPlayerWordleComponent.KEY.get(player).solved) return false;
                if (currentGuess >= guesses.length) return false;

                String guess = guesses[currentGuess];
                if (guess == null || guess.isEmpty()) return false;

                guesses[currentGuess] = guess.substring(0, guess.length()-1);
                return true;
            case 257: //enter
                if (isGuessAnimationPlaying()) return false;
                if (SubmergedPlayerWordleComponent.KEY.get(player).solved) return false;
                if (currentGuess >= guesses.length) return false;
                if (guesses[currentGuess] == null || guesses[currentGuess].length() < 5) {
                    invalidGuess();
                    return false;
                };

                SubmergedPlayerWordleComponent.KEY.get(player).sendC2SGuess(guesses[currentGuess]);
                return true;
            case 256: //escape
                if (this.shouldCloseOnEsc()) {
                    this.close();
                    return true;
                }
        }
        return false;
    }

    public class KeyboardButton extends PressableWidget {
        public final String letter;
        public GuessType guessType;

        public KeyboardButton(int x, int y, String letter) {
            super(x, y, 15, 15, Text.literal(letter));
            this.letter = letter;
            this.guessType = GuessType.EMPTY;
        }

        @Override
        public void onPress() {
            if (WordleScreen.this.isGuessAnimationPlaying()) return;
            if (SubmergedPlayerWordleComponent.KEY.get(player).solved) return;
            if (WordleScreen.this.currentGuess >= WordleScreen.this.guesses.length) return;

            String guess = WordleScreen.this.guesses[WordleScreen.this.currentGuess];
            guess = guess == null ? "" : guess;
            if (guess.length() >= 5) return;

            WordleScreen.this.guesses[WordleScreen.this.currentGuess] = guess.concat(letter);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {}

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
            char chr = letter.charAt(0);
            if (keyboardGuessTypes.containsKey(chr) && keyboardGuessTypes.get(chr) != null) {
                this.guessType = keyboardGuessTypes.get(chr);
            }
            context.getMatrices().push();
            context.getMatrices().translate(this.getX(), this.getY(), 0);
            drawKeyboardButton(context, 0, 0, this.guessType);
            context.getMatrices().push();
            context.getMatrices().translate((double) width/2, (double) height/2 - (double) textRenderer.fontHeight/2, 0);
            context.drawCenteredTextWithShadow(textRenderer, letter, 0, 0, 0xFFFFFF);
            context.getMatrices().pop();
            context.getMatrices().pop();
        }
    }

    public class BackspaceButton extends PressableWidget {
        public BackspaceButton(int x, int y) {
            super(x, y, 22, 15, ScreenTexts.EMPTY);
        }

        @Override
        public void onPress() {
            if (WordleScreen.this.isGuessAnimationPlaying()) return;
            if (SubmergedPlayerWordleComponent.KEY.get(player).solved) return;
            if (WordleScreen.this.currentGuess >= WordleScreen.this.guesses.length) return;

            String guess = WordleScreen.this.guesses[WordleScreen.this.currentGuess];
            if (guess == null || guess.isEmpty()) return;

            WordleScreen.this.guesses[WordleScreen.this.currentGuess] = guess.substring(0, guess.length()-1);
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {}

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {}
    }

    public class EnterButton extends PressableWidget {
        public EnterButton(int x, int y) {
            super(x, y, 23, 15, ScreenTexts.EMPTY); //yeah, enter and backspace aren't the same size, sorry you had to learn this way
        }

        @Override
        public void onPress() {
            if (WordleScreen.this.isGuessAnimationPlaying()) return;
            if (SubmergedPlayerWordleComponent.KEY.get(player).solved) return;
            if (WordleScreen.this.currentGuess >= WordleScreen.this.guesses.length) return;
            if (WordleScreen.this.guesses[WordleScreen.this.currentGuess].length() < 5) {
                WordleScreen.this.invalidGuess();
                return;
            };

            SubmergedPlayerWordleComponent.KEY.get(player).sendC2SGuess(WordleScreen.this.guesses[WordleScreen.this.currentGuess]);
//            WordleScreen.this.playGuessAnimation();
//            WordleScreen.this.currentGuess++;
        }

        @Override
        protected void appendClickableNarrations(NarrationMessageBuilder builder) {}

        @Override
        protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {}
    }

    public class GuessSlot implements Drawable, LayoutWidget {
        private int x;
        private int y;
        private int width;
        private int height;

        private GuessType guessType = GuessType.EMPTY;
        private String letter = "";

        private final Vector2i gridPosition;

        public GuessSlot(int x, int y, int row, int column) {
            this.x = x;
            this.y = y;
            this.width = 25;
            this.height = 25;
            this.gridPosition = new Vector2i(column, row);
//            this.guessType = GuessType.CORRECT;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            if (WordleScreen.this.guesses[gridPosition.y] != null && gridPosition.x < WordleScreen.this.guesses[gridPosition.y].length()) {
                this.letter = String.valueOf(WordleScreen.this.guesses[gridPosition.y].charAt(gridPosition.x));
            } else {
                this.letter = "";
            }
            setGuessType(WordleScreen.this.getGuessTypeForSlot(this.gridPosition.y, this.gridPosition.x));

            context.getMatrices().push();
            context.getMatrices().translate(x, y, 0);

            context.getMatrices().push();
            float scaleOffset = guessAnimation(gridPosition.y, gridPosition.x, this);
            context.getMatrices().translate(0f, MathHelper.lerp(scaleOffset, 25f/2, 0f), 0f);
            context.getMatrices().scale(1f, scaleOffset, 1f);

            context.getMatrices().translate(getTextShake(gridPosition.y), 0, 0);
            SubmergedPlayerWordleComponent wordle = SubmergedPlayerWordleComponent.KEY.get(player);
            if (wordle.solved && currentGuess-1 == this.gridPosition.y) {
                context.getMatrices().push();
                double timeSince = (double) (guessAnimation + guessAnimationLength - System.currentTimeMillis()) / 1000;
                if (!isGuessAnimationPlaying()) {
                    context.getMatrices().translate(0, Math.sin((timeSince * 10) + (Math.PI / 4) * gridPosition.x) * 2, 0);
                }
                WordleScreen.this.drawGuessSlot(context, 0, 0, 1, getGuessType());

                context.getMatrices().push();
                context.getMatrices().translate(25.0/2, 25.0/2 - (double) textRenderer.fontHeight /2, 1);
                context.getMatrices().scale(1.5f, 1.5f, 1.5f);
                context.drawCenteredTextWithShadow(textRenderer, this.letter, 0, 0, 0xFFFFFF);
                context.getMatrices().pop();

                context.getMatrices().pop();
                context.getMatrices().pop();
                context.getMatrices().pop();
                return;
            }
            WordleScreen.this.drawGuessSlot(context, 0, 0, getGuessType());
            context.getMatrices().push();
            context.getMatrices().translate(25.0/2, 25.0/2 - (double) textRenderer.fontHeight /2, 1);
            context.getMatrices().scale(1.5f, 1.5f, 1.5f);
            context.drawCenteredTextWithShadow(textRenderer, this.letter, 0, 0, 0xFFFFFF);
            context.getMatrices().pop();
            context.getMatrices().pop();
            context.getMatrices().pop();
        }

        public void setGuessType(GuessType type) {
            this.guessType = type;
        }

        public GuessType getGuessType() {
            return this.guessType == null ? GuessType.EMPTY : this.guessType;
        }

        public void setLetter(String letter) {
            this.letter = letter;
        }

        public String getLetter() {
            return this.letter;
        }

        @Override
        public void setX(int x) {
            this.x = x;
        }

        @Override
        public void setY(int y) {
            this.y = y;
        }

        @Override
        public int getX() {
            return this.x;
        }

        @Override
        public int getY() {
            return this.y;
        }

        @Override
        public int getWidth() {
            return this.width;
        }

        @Override
        public int getHeight() {
            return this.height;
        }

        @Override
        public void forEachElement(Consumer<Widget> consumer) {
            consumer.accept(this);
        }
    }


}
