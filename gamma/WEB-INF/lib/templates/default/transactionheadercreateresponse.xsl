<?xml version="1.0" encoding="UTF-8" ?>
<xsl:stylesheet xmlns:xsl="http://www.w3.org/1999/XSL/Transform" version="1.0" xmlns="http://www.w3.org/1999/xhtml">
    <xsl:output method="xml" indent="yes"/>
    <xsl:output doctype-public="-//W3C//DTD XHTML 1.0 Strict//EN"/>
    <xsl:output doctype-system="http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd"/>
    <xsl:include href="../bottom.xsl"/>
    
    <xsl:template match="/">
        <html xmlns="http://www.w3.org/1999/xhtml" xml:lang="en" lang="en">
            <head>
                <style type="text/css" media="all"> @import "style.css";</style>
                <title>
                    Product Added
                </title>
                <meta http-equiv="Content-Type" content="text/html; charset= ISO-8859-1"/>
            </head>
            <body>
                <p>
                <xsl:if test="/response/success = 'success'">
                    Successfully added the record <a href="transactionheaderread?id={response/transactionheader/id}&amp;trxnumber={/response/transactionheader/trxnumber}"><xsl:value-of select="/response/transactionheader/notes"/></a> to the transaction <a href="transactionread?id={/response/transactionsetup/relativerecord/id}&amp;trxnumber={/response/transactionheader/trxnumber}">
                    <xsl:value-of select="/response/transactionsetup/relativerecord/worldrecord/name"/></a>
                </xsl:if>
                <xsl:if test="/response/success = 'failure'">
                    Unable to create the new transaction.
                </xsl:if>
                </p>
                <xsl:call-template name="copyright"/>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>