package dev.zeith.configured.struct.mappers;

import dev.zeith.configured.ConfigToken;
import dev.zeith.configured.ConfiguredLib;
import dev.zeith.configured.struct.EntryString;
import dev.zeith.configured.struct.reflection.IField;
import dev.zeith.configured.types.ConfigString;

import java.util.Optional;

public class StringMapper
		implements ITokenMapper<ConfigString, String>
{
	@Override
	public Class<String> getType()
	{
		return String.class;
	}
	
	@Override
	public ConfigToken<ConfigString> getToken()
	{
		return ConfiguredLib.STRING;
	}
	
	@Override
	public String apply(ConfigString element)
	{
		return element.getValue();
	}
	
	@Override
	public void defaultValue(ConfigString element, IField<?> ownerField, String defaultValue)
	{
		defaultValue = Optional.ofNullable(ownerField)
				.flatMap(f -> f.annotation(EntryString.class))
				.map(EntryString::value)
				.orElse(defaultValue);
		
		if(defaultValue != null)
			element.withDefault(defaultValue);
	}
}
