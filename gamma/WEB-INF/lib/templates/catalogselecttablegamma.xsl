<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:import href="attributelink.xsl"/>
    
    <xsl:template name="relationshipcolumnheader">
        <xsl:param name="header"/>
        <xsl:for-each select="$header/*">
            <td class="tableheading">
                <xsl:value-of select="."/>
            </td>
        </xsl:for-each>
    </xsl:template>
    
    <xsl:template name="buildcatalogselecttable">
        <xsl:param name="records"/>
        <xsl:param name="selectionbox"/>
        <xsl:param name="servlet"/>
        <xsl:param name="postlink"/>
        
        <xsl:for-each select="$records/relatives/relative">
            <tr>
                <xsl:if test="$selectionbox = 'true'">
                    <xsl:if test="catalog = ''">
                        <td>
                            <input> 
                                <xsl:attribute name="type">checkbox</xsl:attribute> 
                                <xsl:attribute name="value"><xsl:value-of select="./@relativeid"/></xsl:attribute>
                                <xsl:attribute name="name">checkbox</xsl:attribute>
                            </input>
                        </td>
                    </xsl:if>
                    <xsl:if test="catalog != ''">
                        <td> </td>
                    </xsl:if>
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
                    <xsl:if test="catalog = ''">
                        <xsl:value-of select="worldrecord/name"/>
                    </xsl:if>
                    <xsl:if test="catalog != ''">
                        <xsl:if test="/*/templateinfo/scenario = ''">
                            <a><xsl:attribute name="href"><xsl:value-of select="$servlet"/>?id=<xsl:value-of select="catalog/@id"/>&amp;relativeid=<xsl:value-of select="./@relativeid"/>&amp;page=0<xsl:value-of select="$postlink"/></xsl:attribute>
                            <xsl:value-of select="worldrecord/name"/></a>
                        </xsl:if>
                        <xsl:if test="/*/templateinfo/scenario != ''">
                            <a><xsl:attribute name="href"><xsl:value-of select="$servlet"/>?id=<xsl:value-of select="catalog/@id"/>&amp;relativeid=<xsl:value-of select="./@relativeid"/>&amp;page=0&amp;scenario=<xsl:value-of select="/*/templateinfo/scenario"/><xsl:value-of select="$postlink"/></xsl:attribute>                       
                            <xsl:value-of select="worldrecord/name"/></a>
                        </xsl:if>
                    </xsl:if>
                </td>
                <td>
                    <xsl:if test="catalog = ''">
                        <xsl:value-of select="worldrecord/description"/>
                    </xsl:if>
                    <xsl:if test="catalog != ''">
                        <xsl:if test="/*/templateinfo/scenario = ''">
                            <a><xsl:attribute name="href"><xsl:value-of select="$servlet"/>?id=<xsl:value-of select="catalog/@id"/>&amp;relativeid=<xsl:value-of select="./@relativeid"/>&amp;page=0<xsl:value-of select="$postlink"/></xsl:attribute>                       
                            <xsl:value-of select="worldrecord/description"/></a>
                        </xsl:if>
                        <xsl:if test="/*/templateinfo/scenario != ''">
                            <a><xsl:attribute name="href"><xsl:value-of select="$servlet"/>?id=<xsl:value-of select="catalog/@id"/>&amp;relativeid=<xsl:value-of select="./@relativeid"/>&amp;page=0&amp;scenario=<xsl:value-of select="/*/templateinfo/scenario"/><xsl:value-of select="$postlink"/></xsl:attribute>                       
                            <xsl:value-of select="worldrecord/description"/></a>
                        </xsl:if>
                    </xsl:if>
                </td>
                <xsl:for-each select="columns/*">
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
