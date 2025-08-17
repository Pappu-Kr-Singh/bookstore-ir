<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:template name="attributelink">
    <xsl:param name="link"/>
    <xsl:param name="type"/>
    <xsl:param name="recordid"/>
    <xsl:param name="tableid"/>
    <xsl:param name="linkid"/>
    
        <xsl:if test="$link/@referencetype &gt; '0'">
            <xsl:element name="a">
                <xsl:attribute name="href">repository?tableid=<xsl:value-of select="$link/@referencetype"/>&amp;id=<xsl:value-of select="$link/@id"/>
                </xsl:attribute>
                <xsl:value-of select="$link"/>
            </xsl:element>
            <xsl:element name="input">
                <xsl:attribute name="type">button</xsl:attribute>
                <xsl:attribute name="name">Open</xsl:attribute>
                <xsl:attribute name="value">...</xsl:attribute>
                <xsl:if test="$linkid &gt; '0'">
                    <xsl:attribute name="onclick">openRepository("<xsl:value-of select="$type"/>",<xsl:value-of select="$recordid"/>,<xsl:value-of select="$link/@attributeid"/>,<xsl:value-of select="$tableid"/>,<xsl:value-of select="$linkid"/>);</xsl:attribute>
                </xsl:if>
                <xsl:if test="$linkid &lt; '1'">
                    <xsl:attribute name="onclick">openDialog("<xsl:value-of select="$type"/>",<xsl:value-of select="$recordid"/>,<xsl:value-of select="$link/@attributeid"/>,<xsl:value-of select="$tableid"/>);</xsl:attribute>
                </xsl:if>
            </xsl:element>
        </xsl:if>
        
        <xsl:if test="$link/@referencetype = 'RS'">
            <xsl:element name="a">
                <xsl:attribute name="href">relationship?id=<xsl:value-of select="$link/@id"/>&amp;page=0
                </xsl:attribute>
                <xsl:value-of select="$link"/>
            </xsl:element>
            <xsl:element name="input">
                <xsl:attribute name="type">button</xsl:attribute>
                <xsl:attribute name="name">Open</xsl:attribute>
                <xsl:attribute name="value">...</xsl:attribute>
                <xsl:attribute name="onclick">openDialog("<xsl:value-of select="$type"/>",<xsl:value-of select="$recordid"/>,<xsl:value-of select="$link/@attributeid"/>,<xsl:value-of select="$tableid"/>);</xsl:attribute>
            </xsl:element>
        </xsl:if>
        
        <xsl:if test="$link/@referencetype = 'R'">
            <xsl:element name="a">
                <xsl:attribute name="href">relativeview?id=<xsl:value-of select="$link/@id"/>
                </xsl:attribute>
                <xsl:value-of select="$link"/>
            </xsl:element>
            <xsl:element name="input">
                <xsl:attribute name="type">button</xsl:attribute>
                <xsl:attribute name="name">Open</xsl:attribute>
                <xsl:attribute name="value">...</xsl:attribute>
                <xsl:attribute name="onclick">openDialog("<xsl:value-of select="$type"/>",<xsl:value-of select="$recordid"/>,<xsl:value-of select="$link/@attributeid"/>,<xsl:value-of select="$tableid"/>);</xsl:attribute>
            </xsl:element>
        </xsl:if>

        <xsl:if test="$link/@referencetype='M'">
            <xsl:element name="input">
                <xsl:attribute name="type">text</xsl:attribute>
                <xsl:if test="$type = 'ratt'">
                    <xsl:attribute name="name"><xsl:value-of select="$type"/>-<xsl:value-of select="$recordid"/>-<xsl:value-of select="$link/@attributeid"/></xsl:attribute>
                </xsl:if>
                <xsl:if test="$type = 'satt'">
                    <xsl:attribute name="name"><xsl:value-of select="$type"/>-<xsl:value-of select="$recordid"/>-<xsl:value-of select="$tableid"/>-<xsl:value-of select="$link/@attributeid"/></xsl:attribute>
                </xsl:if>
                <xsl:attribute name="value"><xsl:value-of select="."/></xsl:attribute>
            </xsl:element>
        </xsl:if>
        
        <xsl:if test="$link/@referencetype=''">
            <xsl:element name="input">
                <xsl:attribute name="type">text</xsl:attribute>
                <xsl:if test="$type = 'ratt'">
                    <xsl:attribute name="name"><xsl:value-of select="$type"/>-<xsl:value-of select="$recordid"/>-<xsl:value-of select="$link/@attributeid"/></xsl:attribute>
                </xsl:if>
                <xsl:if test="$type = 'satt'">
                    <xsl:attribute name="name"><xsl:value-of select="$type"/>-<xsl:value-of select="$recordid"/>-<xsl:value-of select="$tableid"/>-<xsl:value-of select="$link/@attributeid"/></xsl:attribute>
                </xsl:if>
                <xsl:attribute name="value"><xsl:value-of select="."/></xsl:attribute>
            </xsl:element>
        </xsl:if>
    </xsl:template>
</xsl:stylesheet>
