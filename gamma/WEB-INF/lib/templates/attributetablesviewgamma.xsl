<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:import href="attributelink.xsl"/>
     
      <xsl:template match="staticattributes/*">
        <xsl:if test="./@description!=''">
            <tr>
                <td>
                    <xsl:value-of select="./@description"/>
                </td> 
                <td>
                    <xsl:call-template name="attributelink">
                        <xsl:with-param name="link" select=".">
                        </xsl:with-param>
                    </xsl:call-template>
                </td>
            </tr>
        </xsl:if>
    </xsl:template>
    
    <xsl:template match="relationshipattributes/*">
        <xsl:if test="./@description!=''">
            <tr>
                <xsl:if test="/relatives/relativerecord/relationshipid != ''">
                    <td>
                        <a href="adddisplaycolumn?relationshipid={/relatives/relativerecord/relationshipid}&amp;ids={@attributeid}"><img src="images/add.gif" title="Add Display Column" border="0"></img></a>
                        <a href="removedisplaycolumn?relationshipid={/relatives/relativerecord/relationshipid}&amp;ids={@attributeid}"><img src="images/delete.gif" title="Remove Display Column" border="0"></img></a>
                    </td>
                </xsl:if>
                <td>
                    <xsl:value-of select="./@description"/>
                </td>
                <td>
                    <xsl:call-template name="attributelink">
                        <xsl:with-param name="link" select=".">
                        </xsl:with-param>
                    </xsl:call-template>
                </td>
            </tr>
        </xsl:if>
    </xsl:template>
    
    <xsl:template name="staticattributes">
        <xsl:param name="list"/>
        <xsl:apply-templates select="$list/staticattributes/*">
            <xsl:sort select="./@description"/>
        </xsl:apply-templates>
    </xsl:template>
    
    <xsl:template name="relationshipattributes">
        <xsl:param name="list"/>
        <xsl:apply-templates select="$list/relationshipattributes/*">
            <xsl:sort select="./@description"/>
        </xsl:apply-templates>
    </xsl:template>
</xsl:stylesheet>
