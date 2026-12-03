package dev.zeith.configured.struct;

import dev.zeith.arity.Tuples;
import dev.zeith.arity.tuples.Tuple3;
import dev.zeith.configured.struct.mappers.*;
import dev.zeith.configured.struct.reflection.IField;
import dev.zeith.configured.types.*;
import org.jetbrains.annotations.*;

import java.lang.reflect.*;
import java.math.*;
import java.util.*;
import java.util.function.*;

public class ConfigStructure
{
	private static final Map<Class<?>, ITokenMapper<?, ?>> TOKENS_BY_TYPE = new HashMap<>();
	
	static
	{
		registerTokenWriter(new IntegerMapper<>(byte.class, BigInteger::byteValue));
		registerTokenWriter(new IntegerMapper<>(Byte.class, BigInteger::byteValue));
		registerTokenWriter(new IntegerMapper<>(short.class, BigInteger::shortValue));
		registerTokenWriter(new IntegerMapper<>(Short.class, BigInteger::shortValue));
		registerTokenWriter(new IntegerMapper<>(long.class, BigInteger::longValue));
		registerTokenWriter(new IntegerMapper<>(Long.class, BigInteger::longValue));
		registerTokenWriter(new IntegerMapper<>(int.class, BigInteger::intValue));
		registerTokenWriter(new IntegerMapper<>(Integer.class, BigInteger::intValue));
		registerTokenWriter(new IntegerMapper<>(BigInteger.class, UnaryOperator.identity()));
		
		registerTokenWriter(new DecimalMapper<>(float.class, BigDecimal::floatValue));
		registerTokenWriter(new DecimalMapper<>(Float.class, BigDecimal::floatValue));
		registerTokenWriter(new DecimalMapper<>(double.class, BigDecimal::doubleValue));
		registerTokenWriter(new DecimalMapper<>(Double.class, BigDecimal::doubleValue));
		registerTokenWriter(new DecimalMapper<>(BigDecimal.class, UnaryOperator.identity()));
		
		registerTokenWriter(new StringMapper());
	}
	
	public static synchronized void registerTokenWriter(ITokenMapper<?, ?> writer)
	{
		TOKENS_BY_TYPE.put(writer.getType(), writer);
	}
	
	@SuppressWarnings("unchecked")
	@Nullable
	public static <A extends ConfigElement<A>, T> ITokenMapper<A, T> getToken(Class<T> type)
	{
		if(type.isArray())
		{
			var sub = getToken(type.getComponentType());
			return sub == null ? null : (ITokenMapper<A, T>) sub.arrayOf();
		}
		
		return (ITokenMapper<A, T>) TOKENS_BY_TYPE.get(type);
	}
	
	public static <T> T createConfig(Supplier<T> newInstance, ConfigObject<?> obj, boolean setDefault)
	{
		return apply(newInstance.get(), obj, setDefault);
	}
	
	public static <T> T apply(T instance, ConfigObject<?> obj, boolean setDefault)
	{
		for(var method : instance.getClass().getMethods())
			if(method.isAnnotationPresent(SetDefaults.class) && method.getParameterCount() == 0)
				try
				{
					method.setAccessible(true);
					method.invoke(instance);
				} catch(IllegalAccessException | InvocationTargetException e)
				{
					e.printStackTrace();
				}
		
		for(var field : instance.getClass().getFields())
		{
			if(field.isAnnotationPresent(Unconfigurable.class)) continue;
			var nameAnn = field.getAnnotation(Name.class);
			var name = nameAnn != null ? nameAnn.value() : field.getName();
			loadField(IField.wrap(field, instance), name, obj, setDefault);
		}
		
		return instance;
	}
	
	@SuppressWarnings({
			"rawtypes",
			"unchecked"
	})
	private static <T> void loadField(final IField<T> field, final String name, final ConfigObject<?> obj, boolean setDefault)
	{
		ITokenMapper<?, T> mapper = getToken(field.getType());
		if(mapper == null)
		{
			var b = field.get();
			if(Modifier.isFinal(field.getModifiers()) && b != null)
			{
				var sub = obj.getCategory(name);
				field.annotation(Comment.class).map(Comment::value).ifPresent(sub::withComment);
				apply(b, sub, setDefault);
			}
			
			return;
		}
		
		var tup = obtain(mapper, name, obj);
		field.annotation(Comment.class).map(Comment::value).ifPresent(tup.a()::withComment);
		if(setDefault) ((ITokenMapper) tup.c()).defaultValue(tup.a(), field, field.get());
		
		field.set(obtain(mapper, name, obj).b());
	}
	
	@NotNull
	private static <A extends ConfigElement<A>, T> Tuple3.Mutable3<A, T, ITokenMapper<A, T>> obtain(@NotNull ITokenMapper<A, T> mapper, String name, ConfigObject<?> obj)
	{
		var a = obj.getElement(mapper.getToken(), name);
		return Tuples.mutable(a, mapper.apply(a), mapper);
	}
}