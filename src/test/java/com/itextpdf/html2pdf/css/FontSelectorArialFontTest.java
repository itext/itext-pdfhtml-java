/*
    This file is part of the iText (R) project.
    Copyright (c) 1998-2027 Apryse Group NV
    Authors: Apryse Software.

    This program is offered under a commercial and under the AGPL license.
    For commercial licensing, contact us at https://itextpdf.com/sales.  For AGPL licensing, see below.

    AGPL licensing:
    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU Affero General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
    GNU Affero General Public License for more details.

    You should have received a copy of the GNU Affero General Public License
    along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package com.itextpdf.html2pdf.css;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.kernel.utils.CompareTool;
import com.itextpdf.layout.font.FontProvider;
import com.itextpdf.styledxmlparser.css.media.MediaDeviceDescription;
import com.itextpdf.styledxmlparser.css.media.MediaType;
import com.itextpdf.styledxmlparser.resolver.font.BasicFontProvider;
import com.itextpdf.test.ExtendedITextTest;

import java.io.File;
import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

@Tag("IntegrationTest")
public class FontSelectorArialFontTest extends ExtendedITextTest {
    private static final String SOURCE_FOLDER = "./src/test/resources/com/itextpdf/html2pdf/css/FontSelectorArialFontTest/";
    private static final String FONT_FOLDER = "./src/test/resources/com/itextpdf/html2pdf/fonts/";
    private static final String DESTINATION_FOLDER = "./target/test/com/itextpdf/html2pdf/css/FontSelectorArialFontTest/";

    public static final String SOURCE_HTML_NAME = "arialTest";

    @BeforeAll
    public static void beforeClass() {
        createDestinationFolder(DESTINATION_FOLDER);
        createDestinationFolder(SOURCE_FOLDER);
    }

    @Test
    public void testArial() throws IOException, InterruptedException {
        String fileName = "testArial";
        ConverterProperties converterProperties = new ConverterProperties()
                .setMediaDeviceDescription(new MediaDeviceDescription(MediaType.PRINT))
                .setFontProvider(new BasicFontProvider());
        runTest(fileName, converterProperties);
    }

    @Test
    public void testArialWithHelveticaAsAnAlias() throws IOException, InterruptedException {
        String fileName = "testArialWithHelveticaAsAnAlias";
        FontProvider fontProvider = new BasicFontProvider();
        fontProvider.getFontSet().addFont(FONT_FOLDER + "FreeSans.ttf", null, "Arial");
        ConverterProperties converterProperties = new ConverterProperties()
                .setMediaDeviceDescription(new MediaDeviceDescription(MediaType.PRINT))
                .setFontProvider(fontProvider);
        runTest(fileName, converterProperties);
    }

    private void runTest(String name, ConverterProperties converterProperties) throws IOException, InterruptedException {
        String htmlPath = SOURCE_FOLDER + SOURCE_HTML_NAME + ".html";
        String pdfPath = DESTINATION_FOLDER + name + ".pdf";
        String cmpPdfPath = SOURCE_FOLDER + "cmp_" + name + ".pdf";
        String diffPrefix = "diff_" + name + "_";
        HtmlConverter.convertToPdf(new File(htmlPath), new File(pdfPath), converterProperties);
        Assertions.assertNull(new CompareTool().compareByContent(pdfPath, cmpPdfPath, DESTINATION_FOLDER, diffPrefix));
    }
}
