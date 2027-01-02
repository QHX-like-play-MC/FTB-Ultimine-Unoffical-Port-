package com.ftbultimineunofficialport.client;

import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.client.ClientGuiEvent;
import dev.architectury.event.events.client.ClientLifecycleEvent;
import dev.architectury.event.events.client.ClientRawInputEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.networking.NetworkManager;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import com.ftbultimineunofficialport.CooldownTracker;
import com.ftbultimineunofficialport.FTBUltimine;
import com.ftbultimineunofficialport.FTBUltimineCommon;
import com.ftbultimineunofficialport.config.FTBUltimineClientConfig;
import com.ftbultimineunofficialport.event.LevelRenderLastEvent;
import com.ftbultimineunofficialport.net.EditConfigPacket;
import com.ftbultimineunofficialport.net.KeyPressedPacket;
import com.ftbultimineunofficialport.net.ModeChangedPacket;
import com.ftbultimineunofficialport.shape.ShapeRegistry;
import com.ftbultimineunofficialport.utils.ShapeMerger;
import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.*;

public class FTBUltimineClient extends FTBUltimineCommon {
	public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(FTBUltimine.rl("keys"));
	public static KeyMapping keyBinding;
	private boolean pressed;
	private boolean canUltimine;
	private List<BlockPos> shapeBlocks = Collections.emptyList();
	private int actualBlocks = 0;
	private List<CachedEdge> cachedEdges = null;
	private BlockPos cachedPos = null;
	public boolean hasScrolledYet = false;
	private long lastToggle = 0;
	public final int INPUT_DELAY = 125;
	private int shapeIdx = 0;  // shape index of client player's current shape
	private int maxPanelWidth = 100;
	private List<IndentedLine> infoPanelList = List.of();

	public FTBUltimineClient() {
		KeyMappingRegistry.register(keyBinding = new KeyMapping("key.ftbultimineunofficialport", InputConstants.KEY_GRAVE, KEY_CATEGORY));

		ClientLifecycleEvent.CLIENT_LEVEL_LOAD.register(__ -> FTBUltimineClientConfig.load());
		ClientLifecycleEvent.CLIENT_SETUP.register(this::onClientSetup);

		ClientTickEvent.CLIENT_PRE.register(this::clientTick);
		ClientGuiEvent.RENDER_HUD.register(this::renderGameOverlay);

		// TODO: remove once #6 gets fixed
		LevelRenderLastEvent.EVENT.register(this::renderInGame);

		ClientRawInputEvent.MOUSE_SCROLLED.register(this::onMouseScrolled);
		ClientRawInputEvent.KEY_PRESSED.register(this::onKeyPress);
	}

	public static Player getClientPlayer() {
		return Minecraft.getInstance().player;
	}

	private void onClientSetup(Minecraft minecraft) {
		ShapeRegistry.freeze();
	}

	@Override
	public void setShape(int shapeIdx, List<BlockPos> blocks) {
		this.shapeIdx = shapeIdx;
		if (blocks != null) {
			actualBlocks = blocks.size();
			int maxRendered = Math.min(actualBlocks, FTBUltimineClientConfig.RENDER_OUTLINE.get());
			shapeBlocks = blocks.subList(0, maxRendered);
			cachedEdges = null;
			updateEdges();
		}
	}

	public static void editConfig(Player player, EditConfigPacket.ConfigType configType) {
		switch (configType) {
			case CLIENT -> editClientConfig();
			case SERVER -> {
				if (CommandPermissionLevels.LEVEL_GAMEMASTERS.check(player.permissions())) {
					editServerConfig();
				}
			}
			case CHOOSE -> {
				if (CommandPermissionLevels.LEVEL_GAMEMASTERS.check(player.permissions())) {
					Minecraft.getInstance().setScreenAndShow(new ChooseConfigScreen(Minecraft.getInstance().gui.screen()));
				} else {
					editClientConfig();
				}
			}
		}
	}

	public static void editServerConfig() {
		Minecraft mc = Minecraft.getInstance();
		mc.setScreenAndShow(ConfigScreens.createServerConfigScreen(mc.gui.screen()));
	}

	public static void editClientConfig() {
		Minecraft mc = Minecraft.getInstance();
		mc.setScreenAndShow(ConfigScreens.createClientConfigScreen(mc.gui.screen()));
	}

	public void renderInGame(SubmitNodeCollector collector) {
		if (!pressed || cachedPos == null || cachedEdges == null || cachedEdges.isEmpty() || !canUltimine) {
			return;
		}

		Minecraft mc = Minecraft.getInstance();
		var projectedView = mc.getEntityRenderDispatcher().camera.position();

		Collection<VoxelShape> shapes = new HashSet<>();
		for (AABB aabb : ShapeMerger.merge(shapeBlocks, cachedPos)) {
			shapes.add(Shapes.create(aabb.inflate(0.005D)));
		}

		// Fabric's level-render pose stack may already carry the camera translation;
		// use a fresh pose like vanilla's submitBlockOutline to avoid double-subtracting the camera.
		PoseStack stack = new PoseStack();
		stack.translate(cachedPos.getX() - projectedView.x,
				cachedPos.getY() - projectedView.y,
				cachedPos.getZ() - projectedView.z);

		VoxelShape outline = orShapes(shapes);
		collector.submitShapeOutline(stack, outline, RenderTypes.LINES, 0xFFFFFFFF, 2.0F, false);
		int alpha = FTBUltimineClientConfig.PREVIEW_LINE_ALPHA.get();
		collector.submitShapeOutline(stack, outline, RenderTypes.LINES_TRANSLUCENT,
				(alpha << 24) | 0xFFFFFF, 2.0F, true);
	}

	public EventResult onMouseScrolled(Minecraft client, double amountX, double amountY) {
		if (pressed && (amountY != 0 || amountX != 0) && isMenuSneaking()) {
			NetworkManager.sendToServer(new ModeChangedPacket(amountX < 0D || amountY < 0D));
			hasScrolledYet = true;
			return EventResult.interruptFalse();
		}

		return EventResult.pass();
	}

	public EventResult onKeyPress(Minecraft client, int keyCode, KeyEvent event) {
		if ((System.currentTimeMillis() - lastToggle) < INPUT_DELAY) {
			return EventResult.pass();
		}

		int key = event.key();
		if (key != InputConstants.KEY_UP && key != InputConstants.KEY_DOWN) {
			return EventResult.pass();
		}

		if (!pressed || !isMenuSneaking()) {
			return EventResult.pass();
		}

		NetworkManager.sendToServer(new ModeChangedPacket(key == InputConstants.KEY_DOWN));
		lastToggle = System.currentTimeMillis();
		hasScrolledYet = true;
		return EventResult.pass();
	}

	private boolean isMenuSneaking() {
		if (!FTBUltimineClientConfig.REQUIRE_SNEAK_FOR_MENU.get()) return true;

		boolean menuKeyBoundToShift = keyBinding.matches(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_LSHIFT))
				|| keyBinding.matches(InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_RSHIFT));
		return menuKeyBoundToShift
				? InputConstants.isKeyDown(InputConstants.KEY_LCONTROL) || InputConstants.isKeyDown(InputConstants.KEY_RCONTROL)
				: InputConstants.isKeyDown(InputConstants.KEY_LSHIFT) || InputConstants.isKeyDown(InputConstants.KEY_RSHIFT);
	}

	private List<IndentedLine> addPressedInfo() {
		ImmutableList.Builder<IndentedLine> builder = ImmutableList.builder();

		Component msg;
		if (CooldownTracker.isOnCooldown(getClientPlayer())) {
			msg = Component.translatable("ftbultimineunofficialport.info.cooldown").withStyle(style -> style.withColor(TextColor.fromRgb(0xBFBF8C)));
		} else if (canUltimine && actualBlocks > 0) {
			msg = Component.translatable("ftbultimineunofficialport.info.active").withStyle(style -> style.withColor(TextColor.fromRgb(0xA3BE8C)));
		} else {
			msg = Component.translatable("ftbultimineunofficialport.info.not_active").withStyle(style -> style.withColor(TextColor.fromRgb(0xBF616A)));
		}
		builder.add(new IndentedLine(0, Component.translatable("ftbultimineunofficialport.info.base", msg)));

		int context = Math.min((ShapeRegistry.shapeCount() - 1) / 2, FTBUltimineClientConfig.SHAPE_MENU_CONTEXT_LINES.get());
		boolean showingMenu = isMenuSneaking();

		if (showingMenu) {
			builder.add(new IndentedLine(0, Component.empty()));
			for (int i = -context; i < 0; i++) {
				builder.add(new IndentedLine(16, ShapeRegistry.getShape(shapeIdx + i).getDisplayName().withStyle(ChatFormatting.GRAY)));
			}
		} else {
			builder.add(new IndentedLine(0, Component.translatable("ftbultimineunofficialport.change_shape.short").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)));
			builder.add(new IndentedLine(0, Component.empty()));
		}

		builder.add(new IndentedLine(showingMenu ? 16 : 0, ShapeRegistry.getShape(shapeIdx).getDisplayName().withStyle(ChatFormatting.YELLOW)));

		if (showingMenu) {
			for (int i = 1; i <= context; i++) {
				builder.add(new IndentedLine(16, ShapeRegistry.getShape(shapeIdx + i).getDisplayName().withStyle(ChatFormatting.GRAY)));
			}
		}

		if (canUltimine && actualBlocks != 0) {
			MutableComponent mining = Component.empty();
			mining.append(Component.translatable("ftbultimineunofficialport.info.blocks", actualBlocks));
			if (actualBlocks > shapeBlocks.size()) {
				mining.append(", ").append(Component.translatable("ftbultimineunofficialport.info.partial_render", shapeBlocks.size()));
			}
			builder.add(new IndentedLine(0, Component.empty()));
			builder.add(new IndentedLine(0, mining.withColor(0xFFA3BE8C)));
		}

		return builder.build();
	}

	public void renderGameOverlay(GuiGraphicsExtractor graphics, DeltaTracker tickDelta) {
		if (pressed) {
			Minecraft mc = Minecraft.getInstance();

			Font font = mc.font;
			int width = Math.max(maxPanelWidth, 10 + infoPanelList.stream().map(l -> font.width(l.text)).max(Integer::compareTo).orElse(100));
			maxPanelWidth = width;
			int height = font.lineHeight * infoPanelList.size();
			float scale = 1f;

			int insetX = FTBUltimineClientConfig.OVERLAY_INSET_X.get();
			int insetY = FTBUltimineClientConfig.OVERLAY_INSET_Y.get();
			var pos = FTBUltimineClientConfig.OVERLAY_POS.get().getPanelPos(
					mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight(),
					(int) (width * scale), (int) (height * scale),
					insetX, insetY
			);

			graphics.pose().pushMatrix();
			graphics.pose().translate((float) pos.x(), (float) pos.y());
			graphics.pose().scale(scale, scale);

			// panel background and border (replaces FTB Library Color4I/GuiHelper)
			graphics.fill(-2, -2, width + 2, height + 2, 0x80808080);
			graphics.fill(-2, -2, width + 2, -1, 0x80808080);
			graphics.fill(-2, height + 1, width + 2, height + 2, 0x80808080);
			graphics.fill(-2, -2, -1, height + 2, 0x80808080);
			graphics.fill(width + 1, -2, width + 2, height + 2, 0x80808080);

			// draw cooldown progress bar if needed
			float f = CooldownTracker.getCooldownRemaining(getClientPlayer());
			if (f < 1f) {
				graphics.fill(0, 0, (int) (width * f) + 1, font.lineHeight + 1, 0xAA40A040);
			}

			if (isMenuSneaking()) {
				// draw the "scrollbar"
				int barUpper = font.lineHeight * 2;
				int barHeight = font.lineHeight * (ShapeRegistry.shapeCount() - 1) - 2;
				int color = 0xC0FFFFFF;
				graphics.fill(3, barUpper, 5, barUpper + barHeight, color);
				graphics.fill(2, barUpper + 1, 6, barUpper + 2, color);
				graphics.fill(1, barUpper + 2, 7, barUpper + 3, color);
				graphics.fill(2, barUpper + barHeight - 2, 6, barUpper + barHeight - 1, color);
				graphics.fill(1, barUpper + barHeight - 3, 7, barUpper + barHeight - 2, color);
			}

			// render the text lines
			int top = 0;
			for (IndentedLine line : infoPanelList) {
				FormattedCharSequence formatted = line.text.getVisualOrderText();
				graphics.text(font, formatted, line.indent, top, 0xFFECEFF4, true);
				top += font.lineHeight;
			}

			graphics.pose().popMatrix();
		}
	}

	public void clientTick(Minecraft mc) {
		if (Minecraft.getInstance().player == null) {
			return;
		}

		boolean p = pressed;

		if ((pressed = keyBinding.isDown()) != p) {
			NetworkManager.sendToServer(new KeyPressedPacket(pressed));

			if (pressed && !hasScrolledYet && mc.player != null) {
				MutableComponent msg1 = Component.translatable(FTBUltimineClientConfig.REQUIRE_SNEAK_FOR_MENU.get() ?
						"ftbultimineunofficialport.change_shape" : "ftbultimineunofficialport.change_shape.no_shift");
				mc.player.sendOverlayMessage(msg1);
			}
		}

		canUltimine = pressed && FTBUltimine.instance.canUltimine(mc.player);

		if (pressed) {
			infoPanelList = addPressedInfo();
		}
	}

	private void updateEdges() {
		if (cachedEdges != null) {
			return;
		}
		if (shapeBlocks.isEmpty()) {
			cachedEdges = Collections.emptyList();
			return;
		}

		cachedPos = shapeBlocks.getFirst();

		double d = 0.005D;

		cachedEdges = new ArrayList<>();

		Collection<VoxelShape> shapes = new HashSet<>();
		for (AABB aabb : ShapeMerger.merge(shapeBlocks, cachedPos)) {
			shapes.add(Shapes.create(aabb.inflate(d)));
		}

		orShapes(shapes).forAllEdges((x1, y1, z1, x2, y2, z2) -> {
			CachedEdge edge = new CachedEdge();
			edge.x1 = (float) x1;
			edge.y1 = (float) y1;
			edge.z1 = (float) z1;
			edge.x2 = (float) x2;
			edge.y2 = (float) y2;
			edge.z2 = (float) z2;
			cachedEdges.add(edge);
		});
	}

	static VoxelShape orShapes(Collection<VoxelShape> shapes) {
		VoxelShape combinedShape = Shapes.empty();
		for (VoxelShape shape : shapes) {
			combinedShape = Shapes.joinUnoptimized(combinedShape, shape, BooleanOp.OR);
		}
		return combinedShape;
	}

	private record IndentedLine(int indent, Component text) {
	}
}
