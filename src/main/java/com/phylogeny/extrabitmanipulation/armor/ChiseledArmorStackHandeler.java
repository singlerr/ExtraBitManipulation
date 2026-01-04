package com.phylogeny.extrabitmanipulation.armor;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles chiseled armor stack rendering and transformations.
 * Ported from Forge 1.12.2 to Fabric 1.20.4.
 */
@Environment(EnvType.CLIENT)
public class ChiseledArmorStackHandeler {
    
    private static final Map<String, Object> modelCache = new HashMap<>();
    
    public static void clearModelCache() {
        modelCache.clear();
    }
    
    public static void removeFromModelCache(String key) {
        modelCache.remove(key);
    }
    
    /**
     * Generates a transformation matrix from GL operations.
     */
    public static Matrix4f generateMatrix(List<GlOperation> operations) {
        Matrix4f matrix = new Matrix4f();
        matrix.identity();
        
        if (operations != null) {
            for (GlOperation op : operations) {
                applyOperation(matrix, op);
            }
        }
        
        return matrix;
    }
    
    private static void applyOperation(Matrix4f matrix, GlOperation op) {
        if (op == null) return;
        
        GlOperation.GlOperationType type = op.getType();
        if (type == GlOperation.GlOperationType.TRANSLATION) {
            matrix.translate(op.getX(), op.getY(), op.getZ());
        } else if (type == GlOperation.GlOperationType.ROTATION) {
            matrix.rotate((float) Math.toRadians(op.getAngle()), op.getX(), op.getY(), op.getZ());
        } else if (type == GlOperation.GlOperationType.SCALE) {
            matrix.scale(op.getX(), op.getY(), op.getZ());
        }
    }
    
    /**
     * Transforms a vector using the given matrix.
     */
    public static Vector3f transformVector(Matrix4f matrix, float x, float y, float z) {
        Vector3f vec = new Vector3f(x, y, z);
        vec.mulPosition(matrix);
        return vec;
    }
}