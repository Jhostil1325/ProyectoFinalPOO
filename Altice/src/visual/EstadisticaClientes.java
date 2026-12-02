package visual;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.beans.Beans;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot3D;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.util.Rotation;

import logico.HiloEstadisticaClientes;

public class EstadisticaClientes extends JDialog
{
	private static final long serialVersionUID = 1L;
	private JLabel lblEstado;
	private JPanel panelGrafico;
	private DefaultPieDataset dataset;
	private HiloEstadisticaClientes hilo;

	public EstadisticaClientes()
	{
		addWindowListener(new WindowAdapter()
		{
			@Override
			public void windowClosing(WindowEvent e)
			{
				if (hilo != null)
				{
					hilo.detener();
				}
			}
		});

		setTitle("Altice - Estad\u00EDstica de Clientes");
		setModal(true);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setBounds(100, 100, 540, 560);
		setLocationRelativeTo(null);
		setResizable(false);
		getContentPane().setBackground(new Color(18, 18, 18));
		getContentPane().setLayout(null);

		JLabel lblTitulo = new JLabel("ALTICE | CLIENTES AL D\u00CDA");
		lblTitulo.setForeground(new Color(0, 168, 232));
		lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblTitulo.setBounds(25, 18, 450, 35);
		getContentPane().add(lblTitulo);

		panelGrafico = new JPanel();
		panelGrafico.setBackground(new Color(18, 18, 18));
		panelGrafico.setBorder(new LineBorder(new Color(55, 55, 55), 1));
		panelGrafico.setBounds(25, 55, 484, 365);
		panelGrafico.setLayout(new BorderLayout());
		getContentPane().add(panelGrafico);

		initGrafico();

		lblEstado = new JLabel("Procesando clientes...");
		lblEstado.setForeground(new Color(180, 180, 180));
		lblEstado.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblEstado.setBounds(25, 430, 484, 20);
		getContentPane().add(lblEstado);

		JButton btnActualizar = new JButton("Actualizar");
		btnActualizar.setFont(new Font("Tahoma", Font.BOLD, 13));
		btnActualizar.setBackground(new Color(0, 168, 232));
		btnActualizar.setForeground(Color.WHITE);
		btnActualizar.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				iniciarHilo();
			}
		});
		btnActualizar.setBounds(140, 462, 115, 28);
		getContentPane().add(btnActualizar);

		JButton btnCerrar = new JButton("Cerrar");
		btnCerrar.setFont(new Font("Tahoma", Font.BOLD, 13));
		btnCerrar.addActionListener(new ActionListener()
		{
			public void actionPerformed(ActionEvent e)
			{
				if (hilo != null)
				{
					hilo.detener();
				}
				dispose();
			}
		});
		btnCerrar.setBounds(275, 462, 115, 28);
		getContentPane().add(btnCerrar);

		if (!Beans.isDesignTime())
		{
			iniciarHilo();
		}
	}

	private void initGrafico()
	{
		dataset = new DefaultPieDataset();
		dataset.setValue("Clientes al d\u00EDa", 0);
		dataset.setValue("Con factura pendiente", 0);
		dataset.setValue("Suspendidos por deuda", 0);

		JFreeChart chart = ChartFactory.createPieChart3D("Estado de Cuenta de Clientes", dataset, true, true, false);
		chart.setBackgroundPaint(new Color(28, 28, 28));
		chart.getTitle().setPaint(Color.WHITE);

		PiePlot3D plot = (PiePlot3D) chart.getPlot();
		plot.setBackgroundPaint(new Color(28, 28, 28));
		plot.setOutlineVisible(false);
		plot.setDepthFactor(0.35);
		plot.setStartAngle(290D);
		plot.setDirection(Rotation.CLOCKWISE);
		plot.setForegroundAlpha(0.85F);
		plot.setSectionPaint("Clientes al d\u00EDa", new Color(46, 204, 113));
		plot.setSectionPaint("Con factura pendiente", new Color(241, 196, 15));
		plot.setSectionPaint("Suspendidos por deuda", new Color(231, 76, 60));

		ChartPanel chartPanel = new ChartPanel(chart);
		panelGrafico.add(chartPanel, BorderLayout.CENTER);
	}

	private void iniciarHilo()
	{
		if (hilo != null && hilo.isAlive())
		{
			hilo.detener();
		}
		dataset.setValue("Clientes al d\u00EDa", 0);
		dataset.setValue("Con factura pendiente", 0);
		dataset.setValue("Suspendidos por deuda", 0);

		hilo = new HiloEstadisticaClientes(this);
		hilo.start();
	}

	public void actualizarGrafico(int alDia, int pendiente, int suspendido, int procesados, int total)
	{
		dataset.setValue("Clientes al d\u00EDa", alDia);
		dataset.setValue("Con factura pendiente", pendiente);
		dataset.setValue("Suspendidos por deuda", suspendido);

		if (total == 0)
		{
			lblEstado.setText("No hay clientes registrados.");
		}
		else if (procesados < total)
		{
			lblEstado.setText("Analizando clientes: " + procesados + " de " + total + "...");
		}
		else
		{
			lblEstado.setText("An\u00E1lisis completado (" + total + " clientes).");
		}
	}
}