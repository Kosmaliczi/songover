package io.github.kosmaliczi.songover.account.directory;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;

public interface AccountDirectory {

    Map<UUID, String> findDisplayNames(Collection<UUID> accountIds);
}
