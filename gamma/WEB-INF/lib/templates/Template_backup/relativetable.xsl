<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:import href="attributelink.xsl"/>
    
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
                <xsl:if test="$selectionbox !='true'">
                    <td>
                        <a><xsl:attribute name="href">relativeview?id=<xsl:value-of select="./@relativeid"/></xsl:attribute><xsl:attribute name="title">More</xsl:attribute>
                        <img src="images/view.gif" alt="More" border="0"/></a>
                        <xsl:text> </xsl:text>
                        <a><xsl:attribute name="href">relativewrite?id=<xsl:value-of select="./@relativeid"/></xsl:attribute><xsl:attribute name="title">Edit</xsl:attribute>
                        <img src="images/edit.gif" alt="Edit" border="0"/></a>
                    </td>
                </xsl:if>
                <td>
                    <a><xsl:attribute name="href">relationship?id=<xsl:value-of select="$records/id"/>&amp;relativeid=<xsl:value-of select="./@relativeid"/>&amp;page=0</xsl:attribute>
                    <xsl:value-of select="worldrecord/name"/></a>
                </td>
                <td>
                    <a><xsl:attribute name="href">relationship?id=<xsl:value-of select="$records/id"/>&amp;relativeid=<xsl:value-of select="./@relativeid"/>&amp;page=0</xsl:attribute>
                    <xsl:value-of select="worldrecord/description"/></a>
                </td>
                <xsl:for-each select="columns/column">
                    <td>
                        <xsl:call-template name="attributelink">
                            <xsl:with-param name="link" select="."/>
                        </xsl:call-template>
                    </td>
                </xsl:for-each>
            </tr>
        </xsl:for-each>
    </xsl:template>
</xsl:stylesheet>
<!-- Stylus Studio meta-information - (c) 2004-2005. Progress Software Corporation. All rights reserved.
<metaInformation>
<scenarios/><MapperMetaTag><MapperInfo srcSchemaPathIsRelative="yes" srcSchemaInterpretAsXML="no" destSchemaPath="" destSchemaRoot="" destSchemaPathIsRelative="yes" destSchemaInterpretAsXML="no"/><MapperBlockPosition></MapperBlockPosition></MapperMetaTag>
</metaInformation>
-->