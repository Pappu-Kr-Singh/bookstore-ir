<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:template name="leftmargin">
    <xsl:param name="output-information"/>
    
        <div class="leftmargin">
            <p>Hot links</p>
            <xsl:element name="a">
                <xsl:attribute name="href">relativeview?id=<xsl:value-of select="$output-information/user/relativerecord/id"/>
                </xsl:attribute>My Home
            </xsl:element>
            <br><a href="http://localhost:8084/web">Login</a></br>
            <br><a href="http://www.kisnet.com">kisnet Corp</a></br>
            <br><a href="http://www.google.com">Google</a></br>
            <br><a href="http://www.f1-live.com">F1</a></br>
            <br><a href="relationship?id=148&amp;page=0">Accessor Menu</a></br>
            <br><a href="relationship?id=8053&amp;page=0">Page Example</a></br>
            <br><a href="transactionread?id=671&amp;trxnumber=4.1">4.1 Header</a></br>
        </div>
    </xsl:template>
</xsl:stylesheet>
<!-- Stylus Studio meta-information - (c) 2004-2005. Progress Software Corporation. All rights reserved.
<metaInformation>
<scenarios/><MapperMetaTag><MapperInfo srcSchemaPathIsRelative="yes" srcSchemaInterpretAsXML="no" destSchemaPath="" destSchemaRoot="" destSchemaPathIsRelative="yes" destSchemaInterpretAsXML="no"/><MapperBlockPosition></MapperBlockPosition></MapperMetaTag>
</metaInformation>
-->