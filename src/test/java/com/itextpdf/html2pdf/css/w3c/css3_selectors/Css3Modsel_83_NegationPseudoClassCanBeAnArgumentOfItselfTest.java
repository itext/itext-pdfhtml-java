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
package com.itextpdf.html2pdf.css.w3c.css3_selectors;

import com.itextpdf.html2pdf.css.w3c.W3CCssTest;

// In Selectors level 4 specification ":not" pseudo-class selector can be an argument of another ":not" selector.
public class Css3Modsel_83_NegationPseudoClassCanBeAnArgumentOfItselfTest extends W3CCssTest {
    @Override
    protected String getHtmlFileName() {
        return "css3-modsel-83.html";
    }
}
