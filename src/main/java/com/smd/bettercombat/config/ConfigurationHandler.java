package com.smd.bettercombat.config;

import com.smd.bettercombat.BetterCombatMod;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.Level;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@SuppressWarnings("BooleanMethodIsAlwaysInverted")
public class ConfigurationHandler
{
    private static final Map<WhitelistType, List<Object>> itemWhitelistMap = new EnumMap<>(WhitelistType.class);
    private static final Map<BlacklistType, List<Object>> offhandBlacklistMap = new EnumMap<>(BlacklistType.class);

    public static void createInstLists() {
        Arrays.stream(WhitelistType.VALUES).forEach(t -> itemWhitelistMap.put(t, new ArrayList<>()));
        Arrays.stream(BlacklistType.VALUES).forEach(t -> offhandBlacklistMap.put(t, new ArrayList<>()));

        Arrays.stream(DamageConfig.melee.itemWhitelist).forEach(s -> {
            int colonIndex = s.indexOf(':');
            if( colonIndex > 0 ) {
                String typeStr = s.substring(0, colonIndex);
                try {
                    WhitelistType type = WhitelistType.valueOf(typeStr);
                    String value = s.substring(colonIndex + 1);
                    switch( type ) {
                        case CLASS: {
                            try {
                                itemWhitelistMap.get(type).add(Class.forName(value));
                            } catch( ClassNotFoundException ignored ) { }
                        } break;
                        case NAME: {
                            Item item = Item.REGISTRY.getObject(new ResourceLocation(value));
                            if( item != null ) {
                                itemWhitelistMap.get(type).add(item);
                            }
                        } break;
                    }
                } catch( IllegalArgumentException ex ) {
                    BetterCombatMod.LOG.log(Level.WARN, String.format("Unknown whitelist type: %s", typeStr));
                }
            }
        });

        Arrays.stream(DamageConfig.melee.offhandBlacklist).forEach(s -> {
            int colonIndex = s.indexOf(':');
            if( colonIndex > 0 ) {
                String typeStr = s.substring(0, colonIndex);
                try {
                    BlacklistType type = BlacklistType.valueOf(typeStr);
                    String value = s.substring(colonIndex + 1);
                    switch( type ) {
                        case ACTION: {
                            try {
                                offhandBlacklistMap.get(type).add(EnumAction.valueOf(value));
                            } catch( IllegalArgumentException ex ) {
                                BetterCombatMod.LOG.log(Level.WARN, String.format("Unknown action type: %s", value));
                            }
                        } break;
                        case ITEMCLASS: case ENTITYCLASS: {
                            try {
                                offhandBlacklistMap.get(type).add(Class.forName(value));
                            } catch( ClassNotFoundException ignored ) { }
                        } break;
                        case ITEMNAME: {
                            Item item = Item.REGISTRY.getObject(new ResourceLocation(value));
                            if( item != null ) {
                                offhandBlacklistMap.get(type).add(item);
                            }
                        } break;
                        case ENTITYNAME: {
                            Class<?> cls = EntityList.getClass(new ResourceLocation(value));
                            if( cls != null ) {
                                offhandBlacklistMap.get(type).add(cls);
                            }
                        } break;
                    }
                } catch( IllegalArgumentException ex ) {
                    BetterCombatMod.LOG.log(Level.WARN, String.format("Unknown blacklist type: %s", typeStr));
                }
            }
        });
    }

    public static boolean isItemAttackUsable(final Item item, final ItemStack mhItem) {
        if( offhandBlacklistMap.get(BlacklistType.ACTION).stream().anyMatch(a -> a == mhItem.getItemUseAction()) ) {
            return false;
        }
        if( offhandBlacklistMap.get(BlacklistType.ITEMCLASS).stream().anyMatch(c -> ((Class<?>) c).isInstance(mhItem.getItem())) ) {
            return false;
        }
        if( offhandBlacklistMap.get(BlacklistType.ITEMNAME).stream().anyMatch(n -> n.equals(mhItem.getItem())) ) {
            return false;
        }

        return itemWhitelistMap.get(WhitelistType.CLASS).stream().anyMatch(c -> ((Class) c).isInstance(item))
               || itemWhitelistMap.get(WhitelistType.NAME).stream().anyMatch(n -> n.equals(item));
    }

    public static boolean isEntityAttackable(final Entity entity) {
        return offhandBlacklistMap.get(BlacklistType.ENTITYCLASS).stream().noneMatch(c -> ((Class) c).isInstance(entity))
               && offhandBlacklistMap.get(BlacklistType.ENTITYNAME).stream().noneMatch(c -> ((Class) c).isInstance(entity));
    }

    private enum WhitelistType {
        CLASS,
        NAME;

        private static final WhitelistType[] VALUES = values();
    }

    private enum BlacklistType {
        ACTION,
        ITEMCLASS,
        ITEMNAME,
        ENTITYCLASS,
        ENTITYNAME;

        private static final BlacklistType[] VALUES = values();
    }
}
