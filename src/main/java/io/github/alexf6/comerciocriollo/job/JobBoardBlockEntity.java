package io.github.alexf6.comerciocriollo.job;

import io.github.alexf6.comerciocriollo.town.TownStanding;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Punto donde se abren los encargos de la zona. No guarda nada: los encargos viven en {@link JobAreas}. */
public class JobBoardBlockEntity extends BlockEntity {

    private static final double REACH = 8.0;

    public JobBoardBlockEntity(BlockPos pos, BlockState state) {
        super(JobBlocks.BOARD_ENTITY, pos, state);
    }

    void openFor(ServerLevel level, Player player) {
        JobAreas areas = JobAreas.of(level);
        new JobBoardMerchant(this, areas, areas.today(level, worldPosition))
                .open(player, Component.translatable("container.comerciocriollo.tablero_encargos",
                        TownStanding.progress(level, worldPosition, player)));
    }

    boolean isReachableBy(Player player) {
        return !isRemoved() && player.level() == level
                && player.distanceToSqr(Vec3.atCenterOf(worldPosition)) <= REACH * REACH;
    }

    static double horizontalDistance(BlockPos a, BlockPos b) {
        return Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ());
    }
}
