package dev.zeith.libs.configured.types;

import dev.zeith.libs.configured.*;
import dev.zeith.libs.configured.io.*;
import dev.zeith.libs.configured.io.StringReader;

import java.io.*;

public class ConfigCategory
		extends ConfigObject<ConfigCategory>
{
	public ConfigCategory(Runnable onChanged, ConfigToken<ConfigCategory> token, String name)
	{
		super(onChanged, token, name);
		this.terminalCharacter = (character, depth) -> character == '}';
	}
	
	public ConfigBoolean getBoolean(String name)
	{
		return getElement(ConfiguredLib.BOOLEAN, name);
	}
	
	public ConfigString getString(String name)
	{
		return getElement(ConfiguredLib.STRING, name);
	}
	
	public ConfigInteger getInteger(String name)
	{
		return getElement(ConfiguredLib.INT, name);
	}
	
	public ConfigDecimal getDecimal(String name)
	{
		return getElement(ConfiguredLib.DECIMAL, name);
	}
	
	@Override
	public boolean read(BufferedReader reader, int depth, String readerStack) throws IOException
	{
		if(StringReader.skipWhitespaces(reader) != '{')
			return false;
		return super.read(reader, depth, readerStack);
	}
	
	@Override
	public void write(BufferedWriter writer, IoNewLiner newLiner) throws IOException
	{
		writer.write("{");
		newLiner.newLine();
		super.write(writer, newLiner);
		newLiner.newLine(-1);
		writer.write("}");
	}
	
	@Override
	public String toString()
	{
		return "ConfigCategory{" +
				"elements=" + elements +
				", name='" + name + '\'' +
				", comment='" + getEscapedComment() + '\'' +
				'}';
	}
}