<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:template name="attributelink">
    <xsl:param name="link"/>
        
        <xsl:if test="$link/@referencetype &gt; '0'">
            <xsl:element name="a">
                <xsl:attribute name="href">repository?tableid=<xsl:value-of select="$link/@referencetype"/>&amp;id=<xsl:value-of select="$link/@id"/>
                </xsl:attribute>
                <xsl:value-of select="$link"/>
            </xsl:element>
        </xsl:if>
        
        <xsl:if test="$link/@referencetype = 'RS'">
            <xsl:element name="a">
                <xsl:attribute name="href">relationship?id=<xsl:value-of select="$link/@id"/>&amp;page=0
                </xsl:attribute>
                <xsl:value-of select="$link"/>
            </xsl:element>
        </xsl:if>
        
        <xsl:if test="$link/@referencetype = 'R'">
            <xsl:element name="a">
                <xsl:attribute name="href">relativeview?id=<xsl:value-of select="$link/@id"/>
                </xsl:attribute>
                <xsl:value-of select="$link"/>
            </xsl:element>
        </xsl:if>
        
        <xsl:if test="$link/@referencetype='M'">
            <xsl:if test="$link = ''">
                <xsl:text></xsl:text>
            </xsl:if>
            <xsl:if test="$link != ''">
                <xsl:value-of select="$link"/>
            </xsl:if>
        </xsl:if>
        
        <xsl:if test="$link/@referencetype='C'">
            <xsl:if test="$link = ''">
                <xsl:text></xsl:text>
            </xsl:if>
            <xsl:if test="$link != ''">
                <xsl:value-of select="$link"/>
            </xsl:if>
        </xsl:if>
        
        <xsl:if test="$link/@referencetype=''">
            <xsl:if test="$link = ''">
                <xsl:text></xsl:text>
            </xsl:if>
            <xsl:if test="$link != ''">
                <xsl:value-of select="$link"/>
            </xsl:if>
        </xsl:if>
        <xsl:if test="$link = ''">
            <xsl:text>&#xA0;</xsl:text>
        </xsl:if>
    </xsl:template>
</xsl:stylesheet>
