package mx.com.cursodia.javaEE2022.api;

import java.io.IOException;

import javax.servlet.http.HttpServletResponse;

import com.google.gson.Gson;

/**
 * Escritura JSON compartida por los servlets de API.
 */
public final class JsonUtil
{
	private static final Gson GSON = new Gson();

	private JsonUtil() {}

	public static void write(HttpServletResponse response, int status, Object body) throws IOException
	{
		response.setStatus(status);
		response.setContentType("application/json;charset=UTF-8");
		response.getWriter().write(GSON.toJson(body));
	}
}
