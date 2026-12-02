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
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import logico.HiloEstadisticaPagos;

public class EstadisticaPagos extends JDialog
{
	private static final long serialVersionUID = 1L;
	private JLabel lblEstado;
	private JPanel panelGrafico;
	private DefaultCategoryDataset dataset;
	private HiloEstadisticaPagos hilo;

	public EstadisticaPagos()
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

		setTitle("Altice - Estad\u00EDstica de Pagos");
		setModal(true);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setBounds(100, 100, 540, 571);
		setLocationRelativeTo(null);
		setResizable(false);
		getContentPane().setBackground(new Color(18, 18, 18));
		getContentPane().setLayout(null);

		JLabel lblTitulo = new JLabel("ALTICE | INGRESOS POR TIPO DE PAGO");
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

		lblEstado = new JLabel("Procesando pagos...");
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
		btnActualizar.setBounds(140, 475, 115, 28);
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
		btnCerrar.setBounds(275, 475, 115, 28);
		getContentPane().add(btnCerrar);

		if (!Beans.isDesignTime())
		{
			iniciarHilo();
		}
	}

	private void initGrafico()
	{
		dataset = new DefaultCategoryDataset();
		dataset.setValue(0, "Efectivo", "M\u00E9todos");
		dataset.setValue(0, "Tarjeta", "M\u00E9todos");
		dataset.setValue(0, "Transferencia", "M\u00E9todos");

		JFreeChart chart = ChartFactory.createBarChart3D("Ingresos Recaudados", "M\u00E9todo de Pago", "Monto (RD$)",
				dataset, PlotOrientation.VERTICAL, true, true, false);
		chart.setBackgroundPaint(new Color(28, 28, 28));
		chart.getTitle().setPaint(Color.WHITE);

		CategoryPlot p = chart.getCategoryPlot();
		p.setBackgroundPaint(new Color(38, 38, 38));
		p.setRangeGridlinePaint(new Color(90, 90, 90));
		p.getDomainAxis().setLabelPaint(Color.WHITE);
		p.getDomainAxis().setTickLabelPaint(Color.WHITE);
		p.getRangeAxis().setLabelPaint(Color.WHITE);
		p.getRangeAxis().setTickLabelPaint(Color.WHITE);

		BarRenderer renderer = (BarRenderer) p.getRenderer();
		renderer.setSeriesPaint(0, new Color(0, 168, 232));
		renderer.setSeriesPaint(1, new Color(46, 204, 113));
		renderer.setSeriesPaint(2, new Color(155, 89, 182));

		ChartPanel chartPanel = new ChartPanel(chart);
		panelGrafico.add(chartPanel, BorderLayout.CENTER);
	}

	private void iniciarHilo()
	{
		if (hilo != null)
		{
			hilo.detener();
		}
		dataset.setValue(0, "Efectivo", "M\u00E9todos");
		dataset.setValue(0, "Tarjeta", "M\u00E9todos");
		dataset.setValue(0, "Transferencia", "M\u00E9todos");

		hilo = new HiloEstadisticaPagos(this);
		hilo.start();
	}

	public void actualizarGrafico(float efectivo, float tarjeta, float transferencia, int procesados, int total)
	{
		dataset.setValue(efectivo, "Efectivo", "M\u00E9todos");
		dataset.setValue(tarjeta, "Tarjeta", "M\u00E9todos");
		dataset.setValue(transferencia, "Transferencia", "M\u00E9todos");

		if (total == 0)
		{
			lblEstado.setText("No hay pagos registrados.");
		}
		else if (procesados < total)
		{
			lblEstado.setText("Analizando pagos: " + procesados + " de " + total + "...");
		}
		else
		{
			lblEstado.setText("An\u00E1lisis completado (" + total + " pagos).");
		}
	}
}