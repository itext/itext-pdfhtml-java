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
import com.itextpdf.html2pdf.attach.ProcessorContext;
import com.itextpdf.html2pdf.attach.util.ContextMappingHelper;
import com.itextpdf.html2pdf.logs.Html2PdfLogMessageConstant;
import com.itextpdf.html2pdf.util.SvgProcessingUtil;
import com.itextpdf.io.source.ByteArrayOutputStream;
import com.itextpdf.io.util.UrlUtil;
import com.itextpdf.kernel.pdf.PdfDictionary;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfName;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.xobject.PdfFormXObject;
import com.itextpdf.kernel.utils.CompareTool;
import com.itextpdf.layout.Document;
import com.itextpdf.styledxmlparser.logs.StyledXmlParserLogMessageConstant;
import com.itextpdf.svg.SvgConstants;
import com.itextpdf.svg.converter.SvgConverter;
import com.itextpdf.svg.element.SvgImage;
import com.itextpdf.svg.exceptions.SvgExceptionMessageConstant;
import com.itextpdf.svg.processors.ISvgConverterProperties;
import com.itextpdf.svg.processors.ISvgProcessorResult;
import com.itextpdf.svg.renderers.ISvgNodeRenderer;
import com.itextpdf.svg.renderers.impl.SvgTagSvgNodeRenderer;
import com.itextpdf.test.ExtendedITextTest;
import com.itextpdf.test.annotations.LogMessage;
import com.itextpdf.test.annotations.LogMessages;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

@Tag("IntegrationTest")
public class HtmlResourceResolverTest extends ExtendedITextTest {

    private static final String SOURCE_FOLDER = "./src/test/resources/com/itextpdf/html2pdf/resolver/resource/HtmlResourceResolverTest/";
    private static final String DESTINATION_FOLDER = "./target/test/com/itextpdf/html2pdf/resolver/resource/HtmlResourceResolverTest/";

    @BeforeAll
    public static void beforeClass() {
        createOrClearDestinationFolder(DESTINATION_FOLDER);
    }

    @Test
    public void resourceResolverHtmlWithSvgTest01() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverHtmlWithSvgTest01.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverHtmlWithSvgTest01.pdf";

        HtmlConverter.convertToPdf(new File(SOURCE_FOLDER + "resourceResolverHtmlWithSvgTest01.html"),
                new File(outPdf));
        Assertions.assertNull(new CompareTool().compareByContent(outPdf, cmpPdf, DESTINATION_FOLDER));
    }

    @Test
    @LogMessages(messages = {
            @LogMessage(messageTemplate = Html2PdfLogMessageConstant.WORKER_UNABLE_TO_PROCESS_OTHER_WORKER, count = 2),
            @LogMessage(messageTemplate = StyledXmlParserLogMessageConstant.UNABLE_TO_RETRIEVE_IMAGE_WITH_GIVEN_BASE_URI,
                    count = 2)
    })
    // Android-Conversion-Ignore-Test (TODO DEVSIX-6612 Unignore tests related to "#" symbol in URL path)
    public void resourceResolverHtmlWithSvgTest02() throws IOException, InterruptedException {
        String baseUri = SOURCE_FOLDER + "%23r%e%2525s@o%25urces/";
        String outPdf = DESTINATION_FOLDER + "resourceResolverHtmlWithSvgTest02.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverHtmlWithSvgTest02.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverHtmlWithSvgTest02.html", outPdf, cmpPdf,
                baseUri);
    }

    @Test
    // Android-Conversion-Ignore-Test (TODO DEVSIX-6612 Unignore tests related to "#" symbol in URL path)
    public void resourceResolverTest07() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverTest07.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverTest07.pdf";

        HtmlConverter.convertToPdf(new File(SOURCE_FOLDER + "resourceResolverTest07.html"), new File(outPdf));

        Assertions.assertNull(new CompareTool().compareByContent(
                outPdf, cmpPdf, DESTINATION_FOLDER, "diff07_"));
    }

    @Test
    @LogMessages(messages = @LogMessage(messageTemplate = Html2PdfLogMessageConstant.NO_WORKER_FOUND_FOR_TAG))
    public void resourceResolverWithoutSharpSymbolTest07A() throws IOException, InterruptedException {
        // Due to the fact that on Android "./src/test/resources" substring will be replaced as abosulte path,
        // base URI resolving will be different from Java. To don't lose the last folder in base URI path after
        // resolving, write back slash (it isn't lost because on Unix system backslash isn't file separator).
        // TODO DEVSIX-6576 Fix base URI resolving in UriResolver class
        String baseUri = SOURCE_FOLDER + "r%e%2525s@o%25urces\\";
        String outPdf = DESTINATION_FOLDER + "resourceResolverWithoutSharpSymbolTest07A.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverTest07A.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverWithoutSharpSymbolTest07A.html", outPdf,
                cmpPdf, baseUri);
    }

    @Test
    // Android-Conversion-Ignore-Test (TODO DEVSIX-6612 Unignore tests related to "#" symbol in URL path)
    @LogMessages(messages = @LogMessage(messageTemplate = Html2PdfLogMessageConstant.NO_WORKER_FOUND_FOR_TAG))
    public void resourceResolverTest07A() throws IOException, InterruptedException {
        // Due to the fact that on Android "./src/test/resources" substring will be replaced as abosulte path,
        // base URI resolving will be different from Java. To don't lose the last folder in base URI path after
        // resolving, write back slash (it isn't lost because on Unix system backslash isn't file separator).
        // TODO DEVSIX-6576 Fix base URI resolving in UriResolver class
        String baseUri = SOURCE_FOLDER + "%23r%e%2525s@o%25urces\\";
        String outPdf = DESTINATION_FOLDER + "resourceResolverTest07A.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverTest07A.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverTest07A.html", outPdf, cmpPdf, baseUri);
    }

    @Test
    // Android-Conversion-Ignore-Test (TODO DEVSIX-6612 Unignore tests related to "#" symbol in URL path)
    public void resourceResolverTest07B() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverTest07B.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverTest07B.pdf";

        HtmlConverter.convertToPdf(new File(
                SOURCE_FOLDER + "#r%e%25s@o%urces/resourceResolverTest07B.html"), new File(outPdf));

        Assertions.assertNull(new CompareTool().compareByContent(
                outPdf, cmpPdf, DESTINATION_FOLDER, "diff07B_"));
    }

    @Test
    // Android-Conversion-Ignore-Test (TODO DEVSIX-6612 Unignore tests related to "#" symbol in URL path)
    @LogMessages(messages = @LogMessage(messageTemplate = Html2PdfLogMessageConstant.NO_WORKER_FOUND_FOR_TAG))
    public void resourceResolverTest07C() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverTest07C.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverTest07C.pdf";

        HtmlConverter.convertToPdf(new File(SOURCE_FOLDER + "#r%e%25s@o%urces/resourceResolverTest07C.html"),
                new File(outPdf), new ConverterProperties().setBaseUri(SOURCE_FOLDER + "#r%e%25s@o%urces/.."));

        Assertions.assertNull(new CompareTool().compareByContent(
                outPdf, cmpPdf, DESTINATION_FOLDER, "diff07C_"));
    }

    @Test
    // Android-Conversion-Ignore-Test (TODO DEVSIX-6612 Unignore tests related to "#" symbol in URL path)
    public void resourceResolverHtmlWithSvgTest03() throws IOException, InterruptedException {
        // Due to the fact that on Android "./src/test/resources" substring will be replaced as abosulte path,
        // base URI resolving will be different from Java. To don't lose the last folder in base URI path after
        // resolving, write back slash (it isn't lost because on Unix system backslash isn't file separator).
        // TODO DEVSIX-6576 Fix base URI resolving in UriResolver class
        String baseUri = SOURCE_FOLDER + "%23r%e%2525s@o%25urces\\";
        String outPdf = DESTINATION_FOLDER + "resourceResolverHtmlWithSvgTest03.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverHtmlWithSvgTest03.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverHtmlWithSvgTest03.html", outPdf, cmpPdf,
                baseUri);
    }

    @Test
    public void resourceResolverHtmlWithSvgWithoutSharpSymbolTest03() throws IOException, InterruptedException {
        // Due to the fact that on Android "./src/test/resources" substring will be replaced as abosulte path,
        // base URI resolving will be different from Java. To don't lose the last folder in base URI path after
        // resolving, write back slash (it isn't lost because on Unix system backslash isn't file separator).
        // TODO DEVSIX-6576 Fix base URI resolving in UriResolver class
        String baseUri = SOURCE_FOLDER + "r%e%2525s@o%25urces\\";
        String outPdf = DESTINATION_FOLDER + "resourceResolverHtmlWithSvgWithoutSharpSymbolTest03.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverHtmlWithSvgTest03.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverHtmlWithSvgWithoutSharpSymbolTest03.html",
                outPdf, cmpPdf, baseUri);
    }

    @Test
    // Android-Conversion-Ignore-Test (TODO DEVSIX-6612 Unignore tests related to "#" symbol in URL path)
    public void resourceResolverHtmlWithSvgTest04() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverHtmlWithSvgTest04.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverHtmlWithSvgTest04.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverHtmlWithSvgTest04.html", outPdf, cmpPdf,
                SOURCE_FOLDER);
    }

    @Test
    // Android-Conversion-Ignore-Test (TODO DEVSIX-6612 Unignore tests related to "#" symbol in URL path)
    public void resourceResolverCssWithSvg() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverCssWithSvg.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverCssWithSvg.pdf";

        HtmlConverter.convertToPdf(new File(SOURCE_FOLDER + "resourceResolverCssWithSvg.html"),
                new File(outPdf));

        Assertions.assertNull(new CompareTool().compareByContent(outPdf, cmpPdf, DESTINATION_FOLDER));
    }

    @Test
    @LogMessages(messages = {
            @LogMessage(messageTemplate = StyledXmlParserLogMessageConstant.UNABLE_TO_RETRIEVE_IMAGE_WITH_GIVEN_BASE_URI),
            @LogMessage(messageTemplate = StyledXmlParserLogMessageConstant.UNABLE_TO_RETRIEVE_STREAM_WITH_GIVEN_BASE_URI),
            @LogMessage(messageTemplate = Html2PdfLogMessageConstant.WORKER_UNABLE_TO_PROCESS_OTHER_WORKER, count = 2)
    })
    public void resourceResolverHtmlWithSvgDifferentLevels() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverHtmlWithSvgDifferentLevels.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverHtmlWithSvgDifferentLevels.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverHtmlWithSvgDifferentLevels.html",
                outPdf, cmpPdf, SOURCE_FOLDER);
    }

    @Test
    public void attemptToProcessBySvgProcessingUtilSvgWithImageTest() {
        // TODO review this test in the scope of DEVSIX-4107
        String fileName = "svgWithImage.svg";
        ProcessorContext context = new ProcessorContext(new ConverterProperties());
        HtmlResourceResolver resourceResolver = new HtmlResourceResolver(SOURCE_FOLDER, context);

        ISvgConverterProperties svgConverterProperties = ContextMappingHelper.mapToSvgConverterProperties(context);
        ISvgProcessorResult res = SvgConverter.parseAndProcess(resourceResolver.retrieveResourceAsInputStream(fileName),
                svgConverterProperties);
        ISvgNodeRenderer imageRenderer = ((SvgTagSvgNodeRenderer) res.getRootRenderer()).getChildren().get(0);
        // Remove the previous result of the resource resolving in order to demonstrate that the resource will be
        // resolved due to setting of baseUri in the SvgProcessingUtil#createXObjectFromProcessingResult method.
        imageRenderer.setAttribute(SvgConstants.Attributes.XLINK_HREF, "res/itextpdf.com/doggo.jpg");

        SvgProcessingUtil processingUtil = new SvgProcessingUtil(resourceResolver);
        PdfDocument document = new PdfDocument(new PdfWriter(new ByteArrayOutputStream()));
        context.reset(document);
        PdfFormXObject pdfFormXObject = processingUtil.createXObjectFromProcessingResult(res, context, true);
        PdfDictionary resources = (PdfDictionary) pdfFormXObject.getResources().getPdfObject().get(PdfName.XObject);
        PdfDictionary fm1Dict = (PdfDictionary) resources.get(new PdfName("Fm1"));
        Assertions.assertTrue(((PdfDictionary) fm1Dict.get(PdfName.Resources)).containsKey(PdfName.XObject));
    }

    @Test
    public void attemptToProcessBySvgProcessingUtilSvgWithSvgTest() {
        // TODO review this test in the scope of DEVSIX-4107
        String fileName = "svgWithSvg.svg";
        ProcessorContext context = new ProcessorContext(new ConverterProperties());
        HtmlResourceResolver resourceResolver = new HtmlResourceResolver(SOURCE_FOLDER, context);

        ISvgConverterProperties svgConverterProperties = ContextMappingHelper.mapToSvgConverterProperties(context);
        ISvgProcessorResult res = SvgConverter
                .parseAndProcess(resourceResolver.retrieveResourceAsInputStream(fileName), svgConverterProperties);
        ISvgNodeRenderer imageRenderer = ((SvgTagSvgNodeRenderer) res.getRootRenderer()).getChildren().get(1);
        // Remove the previous result of the resource resolving in order to demonstrate that the resource will be
        // resolved due to setting of baseUri in the SvgProcessingUtil#createXObjectFromProcessingResult method.
        imageRenderer.setAttribute(SvgConstants.Attributes.XLINK_HREF, "res/itextpdf.com/lines.svg");

        SvgProcessingUtil processingUtil = new SvgProcessingUtil(resourceResolver);
        PdfDocument document = new PdfDocument(new PdfWriter(new ByteArrayOutputStream()));
        context.reset(document);
        PdfFormXObject pdfFormXObject = processingUtil.createXObjectFromProcessingResult(res, context, true);
        PdfDictionary resources = (PdfDictionary) pdfFormXObject.getResources().getPdfObject().get(PdfName.XObject);
        PdfDictionary fm1Dict = (PdfDictionary) resources.get(new PdfName("Fm1"));
        Assertions.assertTrue(((PdfDictionary) fm1Dict.get(PdfName.Resources)).containsKey(PdfName.XObject));
    }

    @Test
    public void svgInsideSvgTest() throws IOException, InterruptedException {
        String svgFileName = "svgInsideSvg.svg";
        String cmpFileName = SOURCE_FOLDER + "cmp_svgInsideSvg.pdf";
        String outFileName = DESTINATION_FOLDER + "svgInsideSvg.pdf";

        try (Document document = new Document(new PdfDocument(new PdfWriter(outFileName)))) {
            ProcessorContext context = new ProcessorContext(new ConverterProperties());
            HtmlResourceResolver resourceResolver = new HtmlResourceResolver(SOURCE_FOLDER, context);
            ISvgConverterProperties svgConverterProperties = ContextMappingHelper.mapToSvgConverterProperties(context);
            ISvgProcessorResult result = SvgConverter.parseAndProcess(
                    resourceResolver.retrieveResourceAsInputStream(svgFileName), svgConverterProperties);

            ISvgNodeRenderer imageRenderer = ((SvgTagSvgNodeRenderer) result.getRootRenderer()).getChildren().get(0);
            ISvgNodeRenderer svgRenderer = ((SvgTagSvgNodeRenderer) result.getRootRenderer()).getChildren().get(2);
            // Remove the previous result of the resource resolving in order to demonstrate that the resource will be
            // resolved due to setting of baseUri in the SvgProcessingUtil#createXObjectFromProcessingResult method.
            // TODO DEVSIX-4107 However the SVG will not be displayed since it is expected to be drawn during
            //  HtmlResourceResolver#processAsSvg call, but document is null, so SvgProcessingUtil#
            //  createSvgImageFromProcessingResult method is called instead of createXObjectFromProcessingResult.
            imageRenderer.setAttribute(SvgConstants.Attributes.XLINK_HREF, "res/itextpdf.com/doggo.jpg");
            svgRenderer.setAttribute(SvgConstants.Attributes.XLINK_HREF, "res/itextpdf.com/lines.svg");

            document.add(new SvgImage(new SvgProcessingUtil(resourceResolver).createXObjectFromProcessingResult(result,
                    context, true)));
        }
        Assertions.assertNull(new CompareTool().compareByContent(outFileName, cmpFileName, DESTINATION_FOLDER, "diff"));
    }

    @Test
    public void resourceResolverSvgEmbeddedSvg() throws IOException, InterruptedException {
        // TODO review this test in the scope of DEVSIX-4107
        String outPdf = DESTINATION_FOLDER + "resourceResolverSvgEmbeddedSvg.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverSvgEmbeddedSvg.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverSvgEmbeddedSvg.html", outPdf, cmpPdf,
                SOURCE_FOLDER);
    }

    @Test
    public void resourceResolverObjectWithSvgEmbeddedSvg() throws IOException, InterruptedException {
        // TODO review this test in the scope of DEVSIX-4107
        String outPdf = DESTINATION_FOLDER + "resourceResolverObjectWithSvgEmbeddedSvg.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverObjectWithSvgEmbeddedSvg.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverObjectWithSvgEmbeddedSvg.html",
                outPdf, cmpPdf, SOURCE_FOLDER);
    }

    @Test
    // TODO DEVSIX-1595
    @LogMessages(messages = @LogMessage(messageTemplate = Html2PdfLogMessageConstant.NO_WORKER_FOUND_FOR_TAG))
    public void resourceResolverTest11() throws IOException, InterruptedException {
        String baseUri = "https://en.wikipedia.org/wiki/Welsh_Corgi";
        String outPdf = DESTINATION_FOLDER + "resourceResolverTest11.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverTest11.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverTest11.html", outPdf, cmpPdf, baseUri);
    }

    @Test
    public void resourceResolverSvgWithImageInlineTest() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverSvgWithImageInline.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverSvgWithImageInline.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverSvgWithImageInline.html", outPdf, cmpPdf,
                SOURCE_FOLDER);
    }

    @Test
    public void resourceResolverSvgWithImageBackgroundTest() throws IOException, InterruptedException {
        //Browsers do not render this
        String outPdf = DESTINATION_FOLDER + "resourceResolverSvgWithImageBackground.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverSvgWithImageBackground.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverSvgWithImageBackground.html",
                outPdf, cmpPdf, SOURCE_FOLDER);
    }

    @Test
    public void resourceResolverSvgWithImageObjectTest() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverSvgWithImageObject.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverSvgWithImageObject.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverSvgWithImageObject.html", outPdf, cmpPdf,
                SOURCE_FOLDER);
    }

    @Test
    @LogMessages(messages = {
            @LogMessage(messageTemplate = StyledXmlParserLogMessageConstant.UNABLE_TO_RETRIEVE_IMAGE_WITH_GIVEN_DATA_URI,
                    count = 3),
            @LogMessage(messageTemplate = Html2PdfLogMessageConstant.WORKER_UNABLE_TO_PROCESS_OTHER_WORKER, count = 3)
    })
    public void resourceResolverSvgDifferentFormatsTest() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverSvgDifferentFormats.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverSvgDifferentFormats.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverSvgDifferentFormats.html",
                outPdf, cmpPdf, SOURCE_FOLDER);
    }

    @Test
    @LogMessages(messages = {
            @LogMessage(messageTemplate = StyledXmlParserLogMessageConstant.UNABLE_TO_RETRIEVE_IMAGE_WITH_GIVEN_DATA_URI),
            @LogMessage(messageTemplate = Html2PdfLogMessageConstant.WORKER_UNABLE_TO_PROCESS_OTHER_WORKER)
    })
    public void resourceResolverNotValidInlineSvgTest() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverNotValidInlineSvg.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverNotValidInlineSvg.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverNotValidInlineSvg.html",
                outPdf, cmpPdf, SOURCE_FOLDER);
    }

    @Test
    @LogMessages(messages = {@LogMessage(messageTemplate = SvgExceptionMessageConstant.NO_ROOT),
            @LogMessage(messageTemplate = Html2PdfLogMessageConstant.WORKER_UNABLE_TO_PROCESS_OTHER_WORKER)})
    public void resourceResolverIncorrectSyntaxTest() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverIncorrectSyntaxObject.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverIncorrectSyntaxObject.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverIncorrectSyntaxObject.html", outPdf, cmpPdf,
                SOURCE_FOLDER);
    }

    @Test
    public void resourceResolverLinkBaseRefTest() throws IOException, InterruptedException {
        String baseUri = SOURCE_FOLDER + "img/";
        String outPdf = DESTINATION_FOLDER + "resourceResolverLinkBaseRef.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverLinkBaseRef.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverLinkBaseRef.html", outPdf, cmpPdf, baseUri);
    }

    @Test
    public void resourceResolverLinkDirectRefTest() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "resourceResolverLinkDirectRef.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_resourceResolverLinkDirectRef.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "resourceResolverLinkDirectRef.html",
                outPdf, cmpPdf, SOURCE_FOLDER);
    }

    @Test
    public void convertToPdfWithRelativeBaseUriTest() throws IOException, InterruptedException {
        String baseUri = SOURCE_FOLDER + "textWithStyleAndImage.html";
        String outPdf = DESTINATION_FOLDER + "convertToPdfWithRelativeBaseUriTest.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_convertToPdfWithRelativeBaseUriTest.pdf";

        convertHtmlFileToPdf(SOURCE_FOLDER + "textWithStyleAndImage.html", outPdf, cmpPdf,
                new ConverterProperties().setBaseUri(baseUri));
    }

    @Test
    @LogMessages(messages = {
            @LogMessage(messageTemplate = StyledXmlParserLogMessageConstant.UNABLE_TO_RETRIEVE_STREAM_WITH_GIVEN_BASE_URI),
            @LogMessage(messageTemplate = StyledXmlParserLogMessageConstant.UNABLE_TO_RETRIEVE_IMAGE_WITH_GIVEN_BASE_URI),
            @LogMessage(messageTemplate = Html2PdfLogMessageConstant.WORKER_UNABLE_TO_PROCESS_OTHER_WORKER)})
    public void convertToPdfWithInvalidBaseUriTest() throws IOException, InterruptedException {
        String invalidBaseUri = "/folderInDiskRoot";
        String outPdf = DESTINATION_FOLDER + "convertToPdfWithInvalidBaseUriTest.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_convertToPdfWithInvalidBaseUriTest.pdf";

        convertHtmlFileToPdf(SOURCE_FOLDER + "textWithStyleAndImage.html", outPdf, cmpPdf,
                new ConverterProperties().setBaseUri(invalidBaseUri));
    }

    @Test
    @LogMessages(messages = {
            @LogMessage(messageTemplate = StyledXmlParserLogMessageConstant.UNABLE_TO_RETRIEVE_STREAM_WITH_GIVEN_BASE_URI),
            @LogMessage(messageTemplate = StyledXmlParserLogMessageConstant.UNABLE_TO_RETRIEVE_IMAGE_WITH_GIVEN_BASE_URI),
            @LogMessage(messageTemplate = Html2PdfLogMessageConstant.WORKER_UNABLE_TO_PROCESS_OTHER_WORKER)})
    public void convertInputStreamToPdfWithoutBaseUriTest() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "convertInputStreamToPdfWithoutBaseUriTest.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_convertInputStreamToPdfWithoutBaseUriTest.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "textWithStyleAndImage.html", outPdf, cmpPdf, null);
    }

    @Test
    public void convertFileToPdfWithoutBaseUriTest() throws IOException, InterruptedException {
        String html = SOURCE_FOLDER + "textWithStyleAndImage.html";
        String outPdf = DESTINATION_FOLDER + "convertFileToPdfWithoutBaseUriTest.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_convertFileToPdfWithoutBaseUriTest.pdf";

        convertHtmlFileToPdf(html, outPdf, cmpPdf, null);
    }

    @Test
    public void convertToPdfWithAbsoluteBaseUriTest() throws IOException, InterruptedException {
        String baseUri = PathUtil.getAbsolutePathToResourcesForHtmlResourceResolverTest();
        String outPdf = DESTINATION_FOLDER + "convertToPdfWithAbsoluteBaseUriTest.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_convertToPdfWithAbsoluteBaseUriTest.pdf";

        convertHtmlFileToPdf(SOURCE_FOLDER + "textWithStyleAndImageWithIncompletePath.html", outPdf, cmpPdf,
                new ConverterProperties().setBaseUri(baseUri));
    }

    @Test
    public void convertToPdfWithBaseUriFromUriTest() throws IOException, InterruptedException {
        String baseUri = PathUtil.getUriToResourcesForHtmlResourceResolverTest();
        String outPdf = DESTINATION_FOLDER + "convertToPdfWithBaseUriFromUriTest.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_convertToPdfWithBaseUriFromUriTest.pdf";

        convertHtmlFileToPdf(SOURCE_FOLDER + "textWithStyleAndImageWithIncompletePath.html", outPdf, cmpPdf,
                new ConverterProperties().setBaseUri(baseUri));
    }

    @Test
    @LogMessages(messages = {
            @LogMessage(messageTemplate = Html2PdfLogMessageConstant.NO_WORKER_FOUND_FOR_TAG),
            @LogMessage(messageTemplate = StyledXmlParserLogMessageConstant.UNABLE_TO_RETRIEVE_IMAGE_WITH_GIVEN_BASE_URI),
            @LogMessage(messageTemplate = Html2PdfLogMessageConstant.WORKER_UNABLE_TO_PROCESS_OTHER_WORKER)
    })
    // TODO DEVSIX-6410 base href on html level is not supported
    public void baseHrefViaHtmlResourceReferenceTest() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "baseHrefViaHtmlResourceReferenceTest.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_baseHrefViaHtmlResourceReferenceTest.pdf";

        convertHtmlFileToPdf(SOURCE_FOLDER + "baseHrefViaHtmlResourceReferenceTest.html", outPdf, cmpPdf,
                new ConverterProperties());
    }

    @Test
    @LogMessages(messages = {
            @LogMessage(messageTemplate = Html2PdfLogMessageConstant.NO_WORKER_FOUND_FOR_TAG),
    })
    // TODO DEVSIX-6410 base href on html level is not supported
    public void baseHrefViaHtmlStylesheetReferenceTest() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "baseHrefViaHtmlStylesheetReferenceTest.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_baseHrefViaHtmlStylesheetReferenceTest.pdf";

        convertHtmlFileToPdf(SOURCE_FOLDER + "baseHrefViaHtmlStylesheetReferenceTest.html", outPdf, cmpPdf,
                new ConverterProperties());
    }

    //Be aware that this test uses resources from https://github.com/XodoDocs/itext-sdk-html2pdf-java,
    //so extra attention needs to be paid when changing related resources
    @Test
    public void convertToPdfWithAbsoluteHttpTest() throws IOException, InterruptedException {
        String outPdf = DESTINATION_FOLDER + "convertToPdfWithAbsoluteHttp.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_convertToPdfWithAbsoluteHttp.pdf";

        convertHtmlFileToPdf(SOURCE_FOLDER + "convertToPdfWithAbsoluteHttp.html", outPdf,
                cmpPdf, new ConverterProperties());
    }

    //Be aware that this test uses resources from https://github.com/XodoDocs/itext-sdk-html2pdf-java,
    //so extra attention needs to be paid when changing related resources
    @Test
    public void convertToPdfWithHttpBaseUriTest() throws IOException, InterruptedException {
        String baseUri = "https://raw.githubusercontent.com/itext/itext-pdfhtml-java/develop/src/test/" +
                "resources/com/itextpdf/html2pdf/resolver/resource/HtmlResourceResolverTest/";
        String outPdf = DESTINATION_FOLDER + "convertToPdfWithHttpBaseUriTest.pdf";
        String cmpPdf = SOURCE_FOLDER + "cmp_convertToPdfWithHttpBaseUriTest.pdf";

        convertHtmlStreamToPdf(SOURCE_FOLDER + "convertToPdfWithHttpBaseUriTest.html", outPdf, cmpPdf,
                baseUri);
    }

    private void convertHtmlStreamToPdf(String htmlPath, String outPdf, String cmpPdf, String baseUri)
            throws IOException, InterruptedException {
        System.out.println("html: " + UrlUtil.getNormalizedFileUriString(htmlPath) + "\n");

        try (FileInputStream fileInputStream = new FileInputStream(htmlPath);
                FileOutputStream fileOutputStream = new FileOutputStream(outPdf)) {
            HtmlConverter.convertToPdf(fileInputStream, fileOutputStream,
                    new ConverterProperties().setBaseUri(baseUri));
        }

        Assertions.assertNull(new CompareTool().compareByContent(outPdf, cmpPdf, DESTINATION_FOLDER));
    }

    private void convertHtmlFileToPdf(String htmlPath, String outPdf, String cmpPdf, ConverterProperties converterProperties)
            throws IOException, InterruptedException {

        System.out.println("html: " + UrlUtil.getNormalizedFileUriString(htmlPath) + "\n");

        HtmlConverter.convertToPdf(new File(htmlPath), new File(outPdf), converterProperties);
        Assertions.assertNull(new CompareTool().compareByContent(outPdf, cmpPdf, DESTINATION_FOLDER));
    }
}
