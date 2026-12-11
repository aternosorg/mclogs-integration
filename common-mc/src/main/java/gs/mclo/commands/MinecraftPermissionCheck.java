package gs.mclo.commands;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.permissions.Permission.Atom;
import net.minecraft.server.permissions.Permission.HasCommandLevel;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.PermissionLevel;
import net.minecraft.server.permissions.PermissionSet;

/**
 * Passes if the permission set has the command level of the permission or its permission node.
 * Commands need a {@link PermissionCheck} as their requirement since 26.4.
 *
 * @param level command level
 * @param node permission node
 */
public record MinecraftPermissionCheck(int level, String node) implements PermissionCheck {
    /**
     * Not registered, the check is only evaluated and never serialized at runtime.
     */
    public static final MapCodec<MinecraftPermissionCheck> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.INT.fieldOf("level").forGetter(MinecraftPermissionCheck::level),
            Codec.STRING.fieldOf("node").forGetter(MinecraftPermissionCheck::node)
    ).apply(i, MinecraftPermissionCheck::new));

    public MinecraftPermissionCheck(Permission permission) {
        this(permission.level(), permission.node());
    }

    @Override
    public boolean check(PermissionSet permissions) {
        return permissions.hasPermission(new HasCommandLevel(PermissionLevel.byId(level)))
                || permissions.hasPermission(new Atom(Identifier.fromNamespaceAndPath("mclogs", node)));
    }

    @Override
    public MapCodec<MinecraftPermissionCheck> codec() {
        return MAP_CODEC;
    }
}
