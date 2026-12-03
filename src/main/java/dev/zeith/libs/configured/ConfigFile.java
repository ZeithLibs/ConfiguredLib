package dev.zeith.libs.configured;

import dev.zeith.libs.configured.io.IoNewLiner;
import dev.zeith.libs.configured.io.buf.IByteBuf;
import dev.zeith.libs.configured.types.ConfigObject;
import lombok.Getter;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Optional;

public class ConfigFile
		extends ConfigObject<ConfigFile>
{
	protected Path path;
	@Getter
	private String version = ConfiguredLib.VERSION;
	
	protected boolean hasChanged;
	
	{
		this.terminalCharacter = (character, depth) -> character <= 0 && depth == 0;
	}
	
	public ConfigFile(Path path)
	{
		this.path = path;
	}
	
	public ConfigFile(IByteBuf buf)
	{
		fromBuffer(buf);
	}
	
	@Override
	protected void onChanged()
	{
		hasChanged = true;
	}
	
	public boolean hasChanged()
	{
		return hasChanged;
	}
	
	public ConfigFile resetChangedMarker()
	{
		hasChanged = false;
		return this;
	}
	
	@Override
	public boolean read(BufferedReader reader, int depth, String readerStack)
			throws IOException
	{
		if(depth != 0) throw new IOException("Invalid depth for config file (" + depth + ")");
		if(reader.read() != '['
				|| reader.read() != 'C'
				|| reader.read() != 'F'
				|| reader.read() != 'G'
				|| reader.read() != '='
		) return false;
		StringBuilder sb = new StringBuilder();
		int c;
		while((c = reader.read()) >= 0 && c != ']') sb.append((char) c);
		if(c != ']') return false;
		this.version = sb.toString();
		var r = super.read(reader, 0, path.getFileName().toString());
		hasChanged = false;
		return r;
	}
	
	@Override
	public void write(BufferedWriter writer, IoNewLiner newLiner)
			throws IOException
	{
		writer.write("[CFG=" + ConfiguredLib.VERSION + "]");
		newLiner.newLine();
		newLiner.newLine();
		super.write(writer, newLiner);
		hasChanged = false;
	}
	
	public Optional<Exception> load()
	{
		if(Files.isRegularFile(path))
		{
			try(var in = Files.newBufferedReader(path, StandardCharsets.UTF_8))
			{
				read(in, 0, "");
				return Optional.empty();
			} catch(Exception e)
			{
				return Optional.of(e);
			}
		}
		
		return Optional.of(new FileNotFoundException(path.toString()));
	}
	
	public Optional<IOException> save()
	{
		if(path == null) return Optional.empty();
		try(var out = Files.newBufferedWriter(path, StandardCharsets.UTF_8))
		{
			write(out, depth -> out.write(System.lineSeparator() + ("\t".repeat(depth))));
		} catch(IOException e)
		{
			return Optional.of(e);
		}
		return Optional.empty();
	}
	
	@Override
	public void toBuffer(IByteBuf buf)
	{
		buf.writeString(version);
		super.toBuffer(buf);
	}
	
	@Override
	public void fromBuffer(IByteBuf buf)
	{
		version = buf.readString();
		super.fromBuffer(buf);
	}
	
	@Override
	public String toString()
	{
		return "ConfigFile{" +
				"file=" + path +
				", version='" + version + '\'' +
				", elements=" + elements +
				'}';
	}
}