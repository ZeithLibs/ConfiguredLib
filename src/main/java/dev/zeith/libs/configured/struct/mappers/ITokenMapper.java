package dev.zeith.libs.configured.struct.mappers;

import dev.zeith.libs.configured.ConfigToken;
import dev.zeith.libs.configured.struct.reflection.IField;
import dev.zeith.libs.configured.types.ConfigElement;

public interface ITokenMapper<T extends ConfigElement<T>, D>
{
	Class<D> getType();
	
	ConfigToken<T> getToken();
	
	D apply(T element);
	
	void defaultValue(T element, IField<?> ownerField, D defaultValue);
	
	@SuppressWarnings("unchecked")
	default ArrayMapper<T, D> arrayOf()
	{
		return new ArrayMapper<>(getType(), (Class<D[]>) getType().arrayType(), getToken().arrayOf(), this::apply, this::defaultValue);
	}
}