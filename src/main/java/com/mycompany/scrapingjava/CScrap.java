package com.mycompany.scrapingjava;

import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;

public class CScrap {

    public void ScrapSitioWeb(JTextField urlSitio, JTable resultado) {
        String url = urlSitio.getText();

        try {
            Document doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0") // evita bloqueos
                    .timeout(10000)
                    .get();
            
            //Document doc = Jsoup.connect(url).get();
            //https://www.mercadolibre.com.pe/
            //System.out.println("Conexion Exitosa");

            // Selectores (pueden cambiar con el tiempo)
            Elements productos = doc.select("a.poly-card__content");
            Elements precios = doc.select("div.poly-component__price");
            Elements preciosOferta = doc.select("div.poly-price__current");

            DefaultTableModel modelo = new DefaultTableModel(
                    new Object[]{"Titulo", "PrecioNormal", "PrecioOferta", "Enlace"}, 0);

            resultado.setModel(modelo);
            modelo.setRowCount(0);

            // Debug (importante)
            System.out.println("Productos encontrados: " + productos.size());

            for (int i = 0; i < productos.size(); i++) {

                String titulo = productos.get(i).text();
                String link = productos.get(i).attr("href");

                // Evitar errores por tamaños distintos
                String precioNormal = "";
                if (i < precios.size()) {
                    precioNormal = precios.get(i)
                            .select("span.andes-money-amount__fraction")
                            .text();
                }

                String precioOfertaFinal = "";
                if (i < preciosOferta.size()) {
                    precioOfertaFinal = preciosOferta.get(i)
                            .select("span.andes-money-amount__fraction")
                            .text();
                }

                modelo.addRow(new Object[]{
                    titulo,
                    precioNormal,
                    precioOfertaFinal,
                    link
                });
            }

            // Si no encuentra nada
            if (productos.size() == 0) {
                modelo.addRow(new Object[]{
                    "Sin resultados",
                    "Revisa la URL o los selectores",
                    "",
                    ""
                });
            }

        } catch (Exception e) {
            DefaultTableModel model = new DefaultTableModel(
                    new Object[]{"Error", "Mensaje"}, 0);

            resultado.setModel(model);
            model.setRowCount(0);
            model.addRow(new Object[]{"Error", e.getMessage()});
        }
    }
}