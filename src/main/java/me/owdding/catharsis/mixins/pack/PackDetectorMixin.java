package me.owdding.catharsis.mixins.pack;

import com.llamalad7.mixinextras.sugar.Local;
import me.owdding.catharsis.hooks.pack.PackDetectorHook;
import net.minecraft.server.packs.repository.PackDetector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.nio.file.Path;
import java.util.List;

//~ if >=26.4 'ForbiddenSymlinkInfo' -> 'ForbiddenLinkInfo'
import net.minecraft.world.level.validation.ForbiddenLinkInfo;

@Mixin(PackDetector.class)
public class PackDetectorMixin implements PackDetectorHook<Object> {

    @Inject(
        at = @At(value = "INVOKE", target = "Ljava/nio/file/attribute/BasicFileAttributes;isRegularFile()Z"),
        method = "detectPackResources",
        cancellable = true
    )
    public void addTar(Path path, List<ForbiddenLinkInfo> forbiddenSymlinkInfos, CallbackInfoReturnable<Object> cir, @Local(index = 3) Path path2) {
        var fileName = path2.getFileName().toString();
        if (fileName.endsWith(".cats")) {
            cir.setReturnValue(this.catharsis$createCatsPack(path2));
        } else if (fileName.contains(".cats") && fileName.endsWith(".zip")) {
            cir.setReturnValue(this.catharsis$createCatsPack(path2));
        }
    }

    @Override
    public Object catharsis$createCatsPack(Path path) {
        return null;
    }
}
