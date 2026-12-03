import dev.zeith.configured.ConfiguredLib;
import dev.zeith.configured.data.*;
import dev.zeith.configured.io.buf.*;
import dev.zeith.configured.struct.ConfigStructure;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.*;
import java.nio.ByteBuffer;
import java.nio.file.*;

public class TestConfigs
{
	@Test
	public void main()
			throws IOException
	{
		var runDir = Path.of("run");
		if(!Files.isDirectory(runDir))
			Files.createDirectories(runDir);
		
		var cfg = ConfiguredLib.create(runDir.resolve("DEMO CONFIG FILE.cfg"), false);
		
		System.out.println("Errors: " + cfg.load());
		
		System.out.println(cfg);
		
		System.out.println("new category.0tes0t = " + cfg
				.getCategory("new category")
				.withComment("Test comment 2!")
				.getBoolean("0tes0t")
				.withDefault(true)
				.withComment("Test boolean")
				.getValue());
		
		System.out.println("new category.0tes0t str = " + cfg
				.getCategory("new category")
				.getString("0tes0t str")
				.withDefault("test\n\tstring\n\\\tvalue")
				.withComment("Test string")
				.getValue());
		
		System.out.println("new category.0tes0t int = " + cfg
				.getCategory("new category")
				.getInteger("0tes0t int")
				.withRange(IntValueRange.minClosed(BigInteger.valueOf(5)))
				.withDefault(4963467349067309463L)
				.withComment("Test comment integer!")
				.getValue());
		
		System.out.println("new category.0tes0t dec = " + cfg
				.getCategory("new category")
				.getDecimal("0tes0t dec")
				.withRange(DecimalValueRange.min(BigDecimal.valueOf(5.5)))
				.withDefault(5.6)
				.withComment("Test comment decimal!")
				.getValue());
		
		if(cfg.hasChanged())
		{
			cfg.save();
			System.out.println("Changes detected, saved.");
		}
		
		Files.write(runDir.resolve("DEMO CONFIG FILE.bin"), WritingBuf.encode(cfg::toBuffer));
		
		System.out.println("Wrote configs to binary file. Reading...");
		System.out.println(ConfiguredLib.createInMemory(new NioByteBuf(ByteBuffer.wrap(Files.readAllBytes(runDir.resolve("DEMO CONFIG FILE.bin"))))));
		
		System.out.println();
		System.out.println();
		System.out.println("Testing structure-based configs:");
		cfg = ConfiguredLib.create(runDir.resolve("TestConfigStructure.cfg"), true);
		var struct = ConfigStructure.createConfig(TestConfigStructure::new, cfg, true);
		System.out.println(struct);
		
		if(cfg.hasChanged())
			cfg.save();
	}
}