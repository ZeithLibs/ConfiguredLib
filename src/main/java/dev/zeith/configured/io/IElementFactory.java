package dev.zeith.configured.io;

import dev.zeith.configured.ConfigToken;
import dev.zeith.configured.types.ConfigElement;

public interface IElementFactory<T extends ConfigElement<T>>
{
	T create(Runnable onChanged, ConfigToken<T> token, String name);
}