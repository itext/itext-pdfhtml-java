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
package com.itextpdf.html2pdf.resolver.resource;

import com.itextpdf.html2pdf.ConverterProperties;
import com.itextpdf.html2pdf.HtmlConverter;
import com.itextpdf.commons.utils.FileUtil;
import com.itextpdf.styledxmlparser.resolver.font.BasicFontProvider;
import com.itextpdf.test.ExtendedITextTest;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

@Tag("IntegrationTest")
public class ResourceReleaseResolverTest extends ExtendedITextTest {

    private static final String SOURCE_FOLDER = "./src/test/resources/com/itextpdf/html2pdf/resolver/resource/";
    private static final String FONT_FOLDER = "./src/test/resources/com/itextpdf/html2pdf/fonts/";
    private static final String DESTINATION_FOLDER = "./target/test/com/itextpdf/html2pdf/resolver/resource/release/";

    @BeforeAll
    public static void beforeClass() {
        createOrClearDestinationFolder(DESTINATION_FOLDER);
    }

    @Test
    public void testThatSvgIsReleasedAfterConversion() throws IOException {
        String dirName = "LocalImageResolverReleaseTest/";
        String htmlFileName = "testWithSvg.html";
        String svgFileName = "imageWithMultipleShapes.svg";
        String imageFileName = "image.png";
        String sourceHtmlFile = SOURCE_FOLDER + dirName + htmlFileName;
        String sourceSvgFile = SOURCE_FOLDER + dirName + svgFileName;
        String sourceImageFile = SOURCE_FOLDER + dirName + imageFileName;

        String workDir = DESTINATION_FOLDER + dirName;
        createDestinationFolder(workDir);
        String targetPdfFile = workDir + "target.pdf";

        String workDirHtmlFile = workDir + htmlFileName;
        String workDirSvgFile = workDir + svgFileName;
        String workDirImageFile = workDir + imageFileName;
        Files.copy(Paths.get(sourceHtmlFile), Paths.get(workDirHtmlFile));
        Files.copy(Paths.get(sourceSvgFile), Paths.get(workDirSvgFile));
        Files.copy(Paths.get(sourceImageFile), Paths.get(workDirImageFile));
        for (int i = 0; i < 10; i++) {
            HtmlConverter.convertToPdf(new File(workDirHtmlFile), new File(targetPdfFile));
        }

        // The resource must be freed after the conversion
        File resourceToBeRemoved = new File(workDirSvgFile);
        resourceToBeRemoved.delete();
        Assertions.assertFalse(resourceToBeRemoved.exists());

        resourceToBeRemoved = new File(workDirImageFile);
        resourceToBeRemoved.delete();
        Assertions.assertFalse(resourceToBeRemoved.exists());
    }

    @Test
    public void testThatLocalFontIsReleasedAfterConversion() throws IOException {
        String dirName = "LocalFontIsReleased/";
        String htmlFileName = "localFontIsReleased.html";
        String fontFileName = "NotoSans-Regular.ttf";
        String sourceHtmlFile = SOURCE_FOLDER + dirName + htmlFileName;
        String sourceFontFile = FONT_FOLDER + fontFileName;

        String workDir = DESTINATION_FOLDER + dirName;
        createDestinationFolder(workDir);
        String targetPdfFile = workDir + "target.pdf";

        String workDirHtmlFile = workDir + htmlFileName;
        String workDirFontFile = workDir + fontFileName;

        Files.copy(Paths.get(sourceHtmlFile), Paths.get(workDirHtmlFile));
        Files.copy(Paths.get(sourceFontFile), Paths.get(workDirFontFile));

        // The issue cannot be reproduced consistently and automatically with just single conversion for some reason
        // Probably related to some optimizations done by JVM
        // It already reproduces with 2 conversions, but here we do more to get rid of possible JVM even trickier optimizations
        for (int i = 0; i < 5; i++) {
            HtmlConverter.convertToPdf(new File(workDirHtmlFile), new File(targetPdfFile));
        }

        // The resource must be freed after the conversion
        File resourceToBeRemoved = new File(workDirFontFile);
        resourceToBeRemoved.delete();
        Assertions.assertFalse(resourceToBeRemoved.exists());
    }

    @Test
    @Disabled("Ignored because currently the font file is not removed and test is failed. Remove this ignore after DEVSIX-3199 is fixed")
    // TODO unignore after DEVSIX-3199 is fixed
    public void testThatAddedFontIsReleasedAfterConversion() throws IOException {
        String dirName = "AddedFontIsReleased/";
        String htmlFileName = "addedFontIsReleased.html";
        String fontFileName = "NotoSans-Regular.ttf";
        String sourceHtmlFile = SOURCE_FOLDER + dirName + htmlFileName;
        String sourceFontFile = FONT_FOLDER + dirName + fontFileName;

        String workDir = DESTINATION_FOLDER + dirName;
        createDestinationFolder(workDir);
        String targetPdfFile = workDir + "target.pdf";

        String workDirFontFile = workDir + fontFileName;
        Files.copy(Paths.get(sourceFontFile), Paths.get(workDirFontFile));

        BasicFontProvider fontProvider = new BasicFontProvider(true, false, false);
        fontProvider.addDirectory(workDir);

        ConverterProperties properties = new ConverterProperties()
                .setBaseUri(SOURCE_FOLDER)
                .setFontProvider(fontProvider);
        HtmlConverter.convertToPdf(new File(sourceHtmlFile), new File(targetPdfFile), properties);

        File resourceToBeRemoved = new File(workDirFontFile);
        FileUtil.deleteFile(resourceToBeRemoved);

        Assertions.assertFalse(resourceToBeRemoved.exists());
    }

    @Test
    public void testThatCssIsReleasedAfterConversion() throws IOException {
        String dirName = "CssIsReleased/";
        String htmlFileName = "cssIsReleased.html";
        String cssFileName = "cssIsReleased.css";
        String sourceHtmlFile = SOURCE_FOLDER + dirName + htmlFileName;
        String sourceCssFile = SOURCE_FOLDER + dirName + cssFileName;

        String workDir = DESTINATION_FOLDER + dirName;
        createDestinationFolder(workDir);
        String targetPdfFile = workDir + "target.pdf";

        String workDirHtmlFile = workDir + htmlFileName;
        String workDirCssFile = workDir + cssFileName;

        Files.copy(Paths.get(sourceHtmlFile), Paths.get(workDirHtmlFile));
        Files.copy(Paths.get(sourceCssFile), Paths.get(workDirCssFile));

        ConverterProperties properties = new ConverterProperties().setBaseUri(workDir);
        HtmlConverter.convertToPdf(new File(workDirHtmlFile), new File(targetPdfFile), properties);

        File resourceToBeRemoved = new File(workDirCssFile);
        FileUtil.deleteFile(resourceToBeRemoved);

        Assertions.assertFalse(resourceToBeRemoved.exists());
    }
}
