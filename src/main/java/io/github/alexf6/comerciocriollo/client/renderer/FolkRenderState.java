package io.github.alexf6.comerciocriollo.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * Estado de renderizado compartido para los mobs del mod con propiedades semánticas explícitas.
 */
public class FolkRenderState extends LivingEntityRenderState {
    public int variant = 0;
    public boolean hasApron = false;
    public boolean hasHat = false;
    public boolean hasPack = false;
    public boolean isSitting = false;
}
