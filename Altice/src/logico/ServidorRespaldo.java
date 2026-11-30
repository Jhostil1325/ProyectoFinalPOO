package logico;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class ServidorRespaldo extends Thread
{
	public static void main(String[] args)
	{
		ServerSocket sfd = null;
		try
		{
			sfd = new ServerSocket(7000);
			System.out.println("Servidor de Respaldo Altice iniciado en puerto 7000...");
		}
		catch (IOException ioe)
		{
			System.out.println("Comunicaci\u00F3n rechazada: " + ioe);
			System.exit(1);
		}

		while (true)
		{
			try
			{
				Socket nsfd = sfd.accept();
				LocalDateTime ahora = LocalDateTime.now();
				DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd_MM_yyyy_HH-mm-ss");
				String fechaConFormato = ahora.format(formato);

				String nombreArchivo = "respaldo_altice_" + fechaConFormato + ".dat";
				System.out.println("Conexi\u00F3n aceptada de: " + nsfd.getInetAddress() + " -> Guardando " + nombreArchivo);

				DataInputStream oos = new DataInputStream(nsfd.getInputStream());
				DataOutputStream escritor = new DataOutputStream(new FileOutputStream(nombreArchivo));

				int unByte;
				try
				{
					while ((unByte = oos.read()) != -1)
					{
						escritor.write(unByte);
					}
					escritor.flush();
					System.out.println("Respaldo completado con \u00E9xito: " + nombreArchivo);
				}
				catch (IOException e)
				{
					System.out.println("Error leyendo/escribiendo bytes: " + e.getMessage());
				}
				finally
				{
					escritor.close();
					oos.close();
					nsfd.close();
				}
			}
			catch (IOException ioe)
			{
				System.out.println("Error en el servidor: " + ioe);
			}
		}
	}
}