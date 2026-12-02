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
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;

import logico.HiloEstadisticaServicios;

public class EstadisticaServicios extends JDialog
{
	private static final long serialVersionUID = 1L;
	private JLabel lblEstado;
	private JPanel panelGrafico;
	private DefaultPieDataset dataset;
	private HiloEstadisticaServicios hilo;

	public EstadisticaServicios()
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

		setTitle("Altice - Estad\u00EDstica de Servicios");
		setModal(true);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setBounds(100, 100, 540, 569);
		setLocationRelativeTo(null);
		setResizable(false);
		getContentPane().setBackground(new Color(18, 18, 18));
		getContentPane().setLayout(null);

		JLabel lblTitulo = new JLabel("ALTICE | SERVICIOS SOLICITADOS");
		lblTitulo.setForeground(new Color(0, 168, 232));
		lblTitulo.setFont(new Font("Tahoma", Font.BOLD, 16));
		lblTitulo.setBounds(25, 18, 450, 35);
		getContentPane().add(lblTitulo);

		panelGrafico = new JPanel();
		panelGrafico.setBackground(new Color(28, 28, 28));
		panelGrafico.setBorder(new LineBorder(new Color(55, 55, 55), 1));
		panelGrafico.setBounds(25, 55, 484, 365);
		panelGrafico.setLayout(new BorderLayout());
		getContentPane().add(panelGrafico);

		initGrafico();

		lblEstado = new JLabel("Procesando contratos...");
		lblEstado.setForeground(new Color(180, 180, 180));
		lblEstado.setFont(new Font("Tahoma", Font.PLAIN, 12));
		lblEstado.setBounds(25, 428, 484, 20);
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
		btnActualizar.setBounds(140, 469, 115, 28);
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
		btnCerrar.setBounds(275, 469, 115, 28);
		getContentPane().add(btnCerrar);

		if (!Beans.isDesignTime())
		{
			iniciarHilo();
		}
	}

	private void initGrafico()
	{
		dataset = new DefaultPieDataset();
		dataset.setValue("Internet", 0);
		dataset.setValue("Televisi\u00F3n", 0);
		dataset.setValue("Telefon\u00EDa", 0);

		JFreeChart chart = ChartFactory.createPieChart("Demanda por Tipo de Servicio", dataset, true, true, false);
		chart.setBackgroundPaint(new Color(28, 28, 28));
		chart.getTitle().setPaint(Color.WHITE);

		PiePlot plot = (PiePlot) chart.getPlot();
		plot.setBackgroundPaint(new Color(28, 28, 28));
		plot.setOutlineVisible(false);
		plot.setSectionPaint("Internet", new Color(0, 168, 232));
		plot.setSectionPaint("Televisi\u00F3n", new Color(26, 188, 156));
		plot.setSectionPaint("Telefon\u00EDa", new Color(230, 126, 34));

		ChartPanel chartPanel = new ChartPanel(chart);
		panelGrafico.add(chartPanel, BorderLayout.CENTER);
	}

	private void iniciarHilo()
	{
		if (hilo != null)
		{
			hilo.detener();
		}
		dataset.setValue("Internet", 0);
		dataset.setValue("Televisi\u00F3n", 0);
		dataset.setValue("Telefon\u00EDa", 0);

		hilo = new HiloEstadisticaServicios(this);
		hilo.start();
	}

	public void actualizarGrafico(int internet, int tv, int telefonia, int procesados, int total)
	{
		dataset.setValue("Internet", internet);
		dataset.setValue("Televisi\u00F3n", tv);
		dataset.setValue("Telefon\u00EDa", telefonia);

		if (total == 0)
		{
			lblEstado.setText("No hay contratos registrados.");
		}
		else if (procesados < total)
		{
			lblEstado.setText("Analizando contratos: " + procesados + " de " + total + "...");
		}
		else
		{
			lblEstado.setText("An\u00E1lisis completado (" + total + " contratos).");
		}
	}
}