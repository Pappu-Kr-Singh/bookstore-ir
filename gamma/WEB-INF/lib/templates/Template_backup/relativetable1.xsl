<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:include href="attributelink.xsl"/>
    
    <xsl:template name="relationshipcolumnheader">
        <xsl:param name="header"/>
        <xsl:for-each select="$header/field">
            <td class="tableheading">
                <xsl:value-of select="."/>
            </td>
        </xsl:for-each>
    </xsl:template>
    
    <xsl:template name="buildrelativetable">
        <xsl:param name="records"/>
        <xsl:param name="selectionbox"/>
        
        <xsl:for-each select="$records/relatives/relative">
            <tr>
                <xsl:if test="$selectionbox = 'true'">
                <td>
                    <input> 
                        <xsl:attribute name="type">checkbox</xsl:attribute> 
                        <xsl:attribute name="value"><xsl:value-of select="./@relativeid"/></xsl:attribute>
                        <xsl:attribute name="name">checkbox</xsl:attribute>
                    </input>
                </td>
                </xsl:if>
                <td>
                    <a><xsl:attribute name="href">relationship?id=<xsl:value-of select="$records/id"/>&amp;relativeid=<xsl:value-of select="./@relativeid"/>&amp;page=0</xsl:attribute>
                    <xsl:value-of select="name"/></a>
                </td>
                <td>
                    <a><xsl:attribute name="href">relativeview?id=<xsl:value-of select="./@relativeid"/></xsl:attribute>
                    <xsl:value-of select="description"/></a>
                </td>
                <xsl:for-each select="columns/column">
                    <td>
                        <xsl:call-template name="attributelink">
                            <xsl:with-param name="link" select=".">
                            </xsl:with-param>
                        </xsl:call-template>
                    </td>
                </xsl:for-each>
            </tr>
        </xsl:for-each>
    </xsl:template>
</xsl:stylesheet>
