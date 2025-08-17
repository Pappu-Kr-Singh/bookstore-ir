<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:template name="relationshippagegamma">
    <p>Page: 
        <xsl:if test="/relationships/relationship/page/number &gt; 0">
            <xsl:element name="a">
                <xsl:attribute name="href">relationship?id=<xsl:value-of select="/relationships/relationship/id"/>&amp;page=<xsl:value-of select="/relationships/relationship/page/number - 1"/>
                </xsl:attribute>back
            </xsl:element>
        </xsl:if>
        
        <xsl:value-of select="/relationships/relationship/page/number + 1"/> of 
        <xsl:value-of select="/relationships/relationship/page/count + 1"/><xsl:text> </xsl:text>
        
        <xsl:if test="/relationships/relationship/page/number &lt; /relationships/relationship/page/count">
            <xsl:element name="a">    
                <xsl:attribute name="href">relationship?id=<xsl:value-of select="/relationships/relationship/id"/>&amp;page=<xsl:value-of select="/relationships/relationship/page/number + 1"/>
                </xsl:attribute>next
            </xsl:element>
        </xsl:if>
    </p>
    </xsl:template>
</xsl:stylesheet>
<!-- Stylus Studio meta-information - (c) 2004-2005. Progress Software Corporation. All rights reserved.
<metaInformation>
<scenarios/><MapperMetaTag><MapperInfo srcSchemaPathIsRelative="yes" srcSchemaInterpretAsXML="no" destSchemaPath="" destSchemaRoot="" destSchemaPathIsRelative="yes" destSchemaInterpretAsXML="no"/><MapperBlockPosition></MapperBlockPosition></MapperMetaTag>
</metaInformation>
-->