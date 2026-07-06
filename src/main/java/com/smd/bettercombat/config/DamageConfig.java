package com.smd.bettercombat.config;

import com.smd.bettercombat.Tags;

import com.cleanroommc.configanytime.ConfigAnytime;
import com.smd.bettercombat.combat.EntityReach;
import com.smd.bettercombat.network.PacketHandler;
import com.smd.bettercombat.network.PacketReachSettings;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = Tags.MOD_ID, name = "bettercombat")
public class DamageConfig {

    @Config.Comment("战斗规则（服务端）")
    @Config.LangKey(Tags.MOD_ID + ".config.global")
    @Config.RequiresMcRestart
    public static Values CONFIG = new Values();

    @Config.Comment("客户端显示")
    @Config.LangKey(Tags.MOD_ID + ".config.render")
    public static RenderValues RENDER_CONFIG = new RenderValues();

    @Config.Comment("近战与副手：蓄力和允许使用的武器。")
    public static Melee melee = new Melee();

    @Config.Comment("交互距离：以格为单位，联机时以服务端配置为准。")
    public static Reach reach = new Reach();

    public static class Reach {
        @Config.Comment("非创造模式下，攻击或交互实体的基础距离（格）。")
        @Config.RangeDouble(min = 0, max = 1024)
        public double entityReach = 3;
        @Config.Comment("创造模式下，攻击或交互实体的基础距离（格）。")
        @Config.RangeDouble(min = 0, max = 1024)
        public double entityReachCreative = 3.5;
        @Config.Comment("非创造模式下，挖掘或交互方块的基础距离（格）。")
        @Config.RangeDouble(min = 0, max = 1024)
        public double reach = 4.5;
        @Config.Comment("创造模式下，挖掘或交互方块的基础距离（格）。")
        @Config.RangeDouble(min = 0, max = 1024)
        public double reachCreative = 5;
        @Config.Comment("视点位于同一骑乘关系中的实体碰撞箱内时，是否允许选中通常禁止骑手交互的实体。")
        public boolean forceInteractionInsideVehicles = true;
    }

    public static class Melee {
        @Config.Name("Refound energy on miss")
        @Config.Comment("空挥时保留攻击蓄力。")
        public boolean refoundEnergy = false;
        @Config.Name("Enable Offhand Attacks")
        @Config.Comment("允许使用副手武器攻击。")
        public boolean enableOffHandAttack = true;

        @Config.Name("Item Whitelist")
        @Config.Comment("允许副手攻击的物品。每行一项：CLASS:完整类名 或 NAME:模组ID:物品名。")
        public String[] itemWhitelist = new String[] {
                "CLASS:net.minecraft.item.ItemSword",
                "CLASS:net.minecraft.item.ItemAxe",
                "CLASS:net.minecraft.item.ItemSpade",
                "CLASS:net.minecraft.item.ItemPickaxe",
                "CLASS:net.minecraft.item.ItemHoe",
                "CLASS:slimeknights.tconstruct.library.tools.SwordCore",
                "CLASS:slimeknights.tconstruct.library.tools.AoeToolCore"
        };
        @Config.Name("Offhand Blacklist")
        @Config.Comment("副手攻击限制，每行一项。主手限制：ACTION、ITEMCLASS、ITEMNAME；目标限制：ENTITYCLASS、ENTITYNAME。格式：类型:值。")
        public String[] offhandBlacklist = new String[] {
                "ACTION:BOW",
                "ACTION:EAT",
                "ACTION:DRINK",
                "ACTION:BLOCK",
                "ENTITYCLASS:net.minecraft.entity.IEntityOwnable",
                "ENTITYCLASS:net.minecraft.entity.item.EntityArmorStand",
                "ENTITYCLASS:net.minecraft.entity.passive.EntityVillager",
                "ENTITYCLASS:net.minecraft.entity.passive.AbstractHorse"
        };
    }

    public static class Values {
        @Config.Comment("受击保护：时长以有效游戏刻（tick）计算。")
        public final DamageFrames damageFrames = new DamageFrames();
        @Config.Comment("玩家出手间隔与兼容设置。")
        public final AttackFrames attackFrames = new AttackFrames();
        @Config.Comment("击退方式与例外伤害来源。")
        public final KnockbackFrames knockbackFrames = new KnockbackFrames();

        public static class DamageFrames {
            @Config.Comment("玩家受击保护与盾牌扣耐久的间隔（tick），分别计时。0 关闭两项保护。")
            @Config.RangeInt(min = 0)
            public int hurtResistantTimePlayer = 10;
            @Config.Comment("保留原有受击规则的实体注册名，每行一个，例如 minecraft:wither。")
            public String[] entityBlacklist = {};
            @Config.Comment("普通生物受到非玩家伤害时共享的保护时间。0 关闭；-1 使用实体原有时长。")
            @Config.RangeInt(min = -1)
            public int nonDirectDamageResistantTime = 10;
        }

        public static class AttackFrames {
            @Config.Comment("最低近战蓄力比例：1 必须蓄满，0 不限制。未达门槛不会出手，也不重置蓄力。伤害仍由原版计算。")
            @Config.RangeDouble(min = 0, max = 1)
            public double attackThresholdPlayer = 1.0;
            @Config.Comment("按武器覆盖最低近战蓄力比例（0 到 1），例如 minecraft:iron_axe:0.5。")
            public String[] itemSource = {
            };
            @Config.Comment("兼容排查：关闭受此开关控制的战斗 Mixin。修改后需重启。")
            public Boolean turnOffMixins = false;
        }

        public static class KnockbackFrames {
            @Config.Comment("开启后按概率抵抗击退；关闭后按抗性衰减击退强度。")
            public boolean knockbackAsAChance = false;
            @Config.Comment("不产生击退的伤害类型，每行一个，例如 indirectSkill。")
            public String[] knockbackExemptSource = {
                    "indirectSkill"
            };
        }
    }

    static {
        ConfigAnytime.register(DamageConfig.class);
    }

    public static class RenderValues {
        @Config.Comment("受伤时的画面效果。")
        public final Rendering rendering = new Rendering();

        public static class Rendering {
            @Config.Comment("受伤时显示镜头晃动效果。")
            public boolean doHurtCameraEffect = true;
        }
    }

    @Mod.EventBusSubscriber(modid = Tags.MOD_ID)
    public static class EventHandler {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if (event.getModID().equals(Tags.MOD_ID)) {
                ConfigManager.sync(Tags.MOD_ID, Config.Type.INSTANCE);
                MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
                if (server != null) server.addScheduledTask(() -> {
                    PacketHandler.instance.sendToAll(new PacketReachSettings());
                    server.getPlayerList().getPlayers().forEach(player -> EntityReach.applyBase(player, player.isCreative()));
                });
                DamageRules.reloadRuntimeCaches();
                ConfigurationHandler.createInstLists();
            }
        }
    }
}
