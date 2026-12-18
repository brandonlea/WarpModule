package dev.sha256.warpModule;

import dev.sha256.shaCore.command.argument.ArgumentException;
import dev.sha256.shaCore.command.argument.ArgumentType;
import org.bukkit.command.CommandSender;

import java.util.List;

public final class WarpArgument implements ArgumentType<Warp> {

    private final WarpService service;
    private final boolean onlyAccessible;

    public WarpArgument(WarpService service, boolean onlyAccessible) {
        this.service = service;
        this.onlyAccessible = onlyAccessible;
    }

    @Override
    public Warp parse(CommandSender sender, String input) throws ArgumentException {
        Warp warp = service.getStorage().get(input);
        if (warp == null) {
            throw new ArgumentException("invalid-choice", "input", input,
                    "choices", String.join(", ", service.getStorage().getNames()));
        }
        return warp;
    }

    @Override
    public List<String> suggest(CommandSender sender) {
        return service.getStorage().getAll().stream()
                .filter(warp -> !onlyAccessible || service.canAccess(sender, warp))
                .map(Warp::name)
                .toList();
    }
}
