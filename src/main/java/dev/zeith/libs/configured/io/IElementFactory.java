package dev.zeith.libs.configured.io;

import dev.zeith.libs.configured.ConfigToken;
import dev.zeith.libs.configured.types.ConfigElement;

public interface IElementFactory<T extends ConfigElement<T>>
{
	T create(Runnable onChanged, ConfigToken<T> token, String name);
}