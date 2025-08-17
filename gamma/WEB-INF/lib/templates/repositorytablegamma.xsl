<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:template name="repositorytable">
    <xsl:param name="linktoparent"/>
    <xsl:param name="records"/>
    <xsl:param name="editmode"/>
    
        <table>
            <tr>
                <xsl:if test="$editmode = 'true'">
                    <td class="tableheading">Select</td>
                </xsl:if>
                <td class="tableheading">Name</td>
                <td class="tableheading">Description</td>
            </tr>
            <xsl:for-each select="$records">
                <tr>
                    <xsl:if test="$editmode = 'true'">
                        <td>
                            <input>
                                <xsl:attribute name="type">checkbox</xsl:attribute> 
                                <xsl:attribute name="value"><xsl:value-of select="id"/></xsl:attribute>
                                <xsl:attribute name="name">checkbox</xsl:attribute>
                            </input>
                        </td>
                    </xsl:if>
                    <td>
                        <xsl:if test="$linktoparent = 'false'">
                            <xsl:value-of select="name"/>
                        </xsl:if>
                        <xsl:if test="$linktoparent = 'true'">
                            <a><xsl:attribute name="href">repositorytable?tableid=<xsl:value-of select="tableid"/>&amp;linkid=<xsl:value-of select="id"/></xsl:attribute><xsl:value-of select="name"/></a>
                        </xsl:if>
                    </td>
                    <td>
                        <xsl:value-of select="description"/>
                    </td>
                </tr>
            </xsl:for-each>
        </table>
    </xsl:template>
</xsl:stylesheet>
