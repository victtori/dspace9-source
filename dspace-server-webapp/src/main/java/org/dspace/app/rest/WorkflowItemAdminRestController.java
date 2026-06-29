/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest;

import static org.dspace.app.rest.utils.RegexUtils.REGEX_REQUESTMAPPING_IDENTIFIER_AS_DIGIT;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.http.HttpServletRequest;
import org.dspace.app.rest.utils.ContextUtil;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.WorkspaceItem;
import org.dspace.content.service.InstallItemService;
import org.dspace.core.Context;
import org.dspace.xmlworkflow.service.XmlWorkflowService;
import org.dspace.xmlworkflow.storedcomponents.XmlWorkflowItem;
import org.dspace.xmlworkflow.storedcomponents.service.XmlWorkflowItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.rest.webmvc.ControllerUtils;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Administrative workflow actions for workflow items.
 */
@RestController
@RequestMapping("/api/admin/workflowitems" + REGEX_REQUESTMAPPING_IDENTIFIER_AS_DIGIT)
public class WorkflowItemAdminRestController {

    @Autowired
    private XmlWorkflowItemService xmlWorkflowItemService;

    @Autowired
    private XmlWorkflowService xmlWorkflowService;

    @Autowired
    private InstallItemService installItemService;

    /**
     * Publish a workflow item directly as an administrator.
     * The workflow item is first returned to a workspace item and then installed in the archive.
     *
     * @param id workflow item id
     * @param request current request
     * @return empty response on success
     * @throws SQLException if database access fails
     * @throws IOException if I/O fails
     * @throws AuthorizeException if authorization fails
     */
    @PostMapping("/publish")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<RepresentationModel<?>> adminPublish(@PathVariable Integer id, HttpServletRequest request)
        throws SQLException, IOException, AuthorizeException {
        Context context = ContextUtil.obtainContext(request);

        XmlWorkflowItem workflowItem = xmlWorkflowItemService.find(context, id);
        if (workflowItem == null) {
            throw new ResourceNotFoundException("No such workflow item: " + id);
        }

        WorkspaceItem workspaceItem = xmlWorkflowService.abort(context, workflowItem, context.getCurrentUser());
        installItemService.installItem(context, workspaceItem);
        context.complete();

        return ControllerUtils.toEmptyResponse(HttpStatus.NO_CONTENT);
    }
}
